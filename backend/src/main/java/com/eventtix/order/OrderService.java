package com.eventtix.order;

import com.eventtix.event.entities.EventSection;
import com.eventtix.order.dtos.CheckoutResponse;
import com.eventtix.order.dtos.CreateOrderRequest;
import com.eventtix.order.entities.Order;
import com.eventtix.order.entities.OrderStatus;
import com.eventtix.order.entities.OrderStatusEnum;
import com.eventtix.order.exceptions.CannotFindOrderStatusEntityException;
import com.eventtix.order.exceptions.TicketPriceMismatchException;
import com.eventtix.orderBillingDetails.OrderBillingDetailsMapper;
import com.eventtix.orderBillingDetails.OrderBillingDetailsRepository;
import com.eventtix.orderBillingDetails.entities.OrderBillingDetails;
import com.eventtix.orderBillingDetails.entities.OrderBillingDetailsSnapshot;
import com.eventtix.orderBillingDetails.exceptions.OrderBillingDetailsNotFoundException;
import com.eventtix.payment.PaymentProviderRegistry;
import com.eventtix.payment.PaymentSessionStatus;
import com.eventtix.payment.dtos.PaymentLineItemData;
import com.eventtix.payment.exceptions.PaymentAlreadyInProgressException;
import com.eventtix.ticket.TicketRepository;
import com.eventtix.ticket.TicketService;
import com.eventtix.ticket.entities.Ticket;
import com.eventtix.ticket.entities.TicketStatusEnum;
import com.eventtix.ticket.exceptions.ReservationExpiredException;
import com.eventtix.user.exceptions.CouldNotFindRelatedUserEntityUponAuthException;
import com.eventtix.user.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    // The initial hold of the tickets which is used when the user proceeds from the cart (TicketService.startReservationOfUserCart)
    // then the user has 15 minutes to complete the checkout (currently choose order billing details).
    public static final Duration ORDER_AND_TICKET_RESERVATION_DURATION = Duration.ofMinutes(15);
    // Stripe checkout sessions have to live for at least 30 minutes, so at the checkout the reservation is extended to cover
    // the whole payment window.
    public static final Duration PAYMENT_SESSION_DURATION = Duration.ofMinutes(35);
    // The tickets are even held a bit longer than the session, so a payment finished in the last second can still be
    // confirmed by the webhook.
    public static final Duration PAYMENT_RESERVATION_BUFFER = Duration.ofMinutes(5);

    private final UserOrderNumberGenerator userOrderNumberGenerator;
    private final TicketService ticketService;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final OrderRepository orderRepository;
    private final OrderBillingDetailsRepository orderBillingDetailsRepository;
    private final OrderBillingDetailsMapper orderBillingDetailsMapper;
    private final PaymentProviderRegistry paymentProviderRegistry;

    private record TicketPriceMismatchData(Ticket ticket, EventSection relatedEventSection, BigDecimal expectedPrice, BigDecimal actualPrice) {}
    @Transactional(dontRollbackOn = {TicketPriceMismatchException.class,
        ReservationExpiredException.class})
    public CheckoutResponse checkout(@Valid CreateOrderRequest request) {
        var relatedUser = userRepository.findById(request.getUserId()).orElseThrow(CouldNotFindRelatedUserEntityUponAuthException::new);
        var billingDetails = getUserBillingDetails(request.getBillingDetailsId(), relatedUser.getId());

        // The user could have gone back from the Stripe page via cancel_url and then tried to create a new order,
        // therefore we have to cancel any pending orders that the user might have.
        cancelPendingOrders(relatedUser.getId());

        // Automatically here happens the check whether the user has tickets in their cart, and if not, a CartEmptyException is thrown.
        var userCartTicketsByEventIdMap = ticketService.getUserReservedTicketsByEventIdMap(relatedUser);

        HashMap<Ticket, TicketService.GetTicketEventDataResult> ticketToEventDataMap = new HashMap<>();
        for (var entry : userCartTicketsByEventIdMap.entrySet()) {
            var tickets = entry.getValue().tickets();
            for (var ticket : tickets) {
                var relatedEvent = entry.getValue().relatedEvent();
                // Here also happens the check whether the event is active as well as the related section.
                var res = ticketService.getTicketEventData(ticket.getEvent().getId(),
                        ticket.getStandingSection() != null ? ticket.getStandingSection().getId() : null,
                        ticket.getSeat() != null ? ticket.getSeat().getId() : null,
                        relatedEvent);
                ticketToEventDataMap.put(ticket, res);
            }
        }

        List<TicketPriceMismatchData> ticketPriceMismatchDataList = new ArrayList<>();
        for (var entry : ticketToEventDataMap.entrySet()) {
            var ticket = entry.getKey();
            var eventData = entry.getValue();
            var relatedEventSection = eventData.relatedEventSection();
            var expectedPrice = relatedEventSection.getEffectivePrice();
            var actualPrice = ticket.getEffectivePrice();
            if (!expectedPrice.amount().equals(actualPrice.amount())) {
                ticketPriceMismatchDataList.add(new TicketPriceMismatchData(ticket, relatedEventSection, expectedPrice.amount(), actualPrice.amount()));
            }
        }
        if (!ticketPriceMismatchDataList.isEmpty()) {
            for (var mismatchData : ticketPriceMismatchDataList) {
                var relatedTicket = mismatchData.ticket();
                var relatedEventSection = mismatchData.relatedEventSection();
                relatedTicket.setPrice(relatedEventSection.getPrice());
                relatedTicket.setDiscount(relatedEventSection.getDiscount());
                ticketRepository.save(relatedTicket);
            }
            Map<String, List<String>> mismatches = ticketPriceMismatchDataList.stream()
                    .collect(Collectors.groupingBy(
                            mismatchData -> mismatchData.ticket().getId().toString(),
                            Collectors.mapping(
                                    mismatchData -> String.format(
                                            "Price for the ticket with ID %s changed from %s to %s.",
                                            mismatchData.ticket().getId(),
                                            mismatchData.actualPrice(),
                                            mismatchData.expectedPrice()
                                    ),
                                    Collectors.toList()
                            )
                    ));
            throw new TicketPriceMismatchException(mismatches);
        }
        var tickets = ticketToEventDataMap.keySet().stream().toList();
        var totalPrice = Ticket.getTotalEffectivePriceForTickets(tickets);

        // Extending the reservation for the entirety of the whole payment window.
        var sessionExpiresAt = Instant.now().plus(PAYMENT_SESSION_DURATION);
        var ticketsReservedUntil = sessionExpiresAt.plus(PAYMENT_RESERVATION_BUFFER);

        var newOrder = new Order();
        newOrder.setUser(relatedUser);
        newOrder.setExpiresAt(Instant.now().plus(ORDER_AND_TICKET_RESERVATION_DURATION));
        newOrder.setStatus(getOrderStatusEntityByName(OrderStatusEnum.PENDING));
        newOrder.setUserOrderNumber(generateUserOrderNumber(relatedUser.getId()));
        newOrder.setBillingDetailsSnapshot(toSnapshot(billingDetails));
        for (var ticket: tickets) {
            ticket.setReservedUntil(ticketsReservedUntil);
            ticket.setOrder(newOrder);
        }
        newOrder.setTickets(tickets);
        newOrder.setTotalPrice(totalPrice);
        // Flush to get the generated ID, which is passed to stripe
        orderRepository.saveAndFlush(newOrder);

        // If this call fails, then the rollback kicks in and the order can be simply retried.
        var paymentProvider = paymentProviderRegistry.getActive();
        List<PaymentLineItemData> paymentLineItemData = new ArrayList<>();
        for (var entry : ticketToEventDataMap.entrySet()) {
            var ticket = entry.getKey();
            var relatedEventData = entry.getValue();
            paymentLineItemData.add(
                    new PaymentLineItemData(
                            createProductNameForTicket(ticket, relatedEventData),
                            ticket.getEffectivePrice().amount(),
                            1L
                    )
            );
        }

        var paymentSession = paymentProvider.createCheckoutSession(newOrder, paymentLineItemData, billingDetails.getEmail(), sessionExpiresAt);
        newOrder.setPaymentSessionId(paymentSession.getSessionId());
        newOrder.setPaymentProvider(paymentProvider.getType());

        return new CheckoutResponse(newOrder.getId(), paymentSession.getUrl(), sessionExpiresAt);
    }

    // Called by the webhook when the payment has been completed.
    @Transactional
    public void markOrderAsPaid(String paymentSessionId) {
        var order = orderRepository.findByPaymentSessionIdForUpdate(paymentSessionId).orElse(null);
        if (order == null) {
            log.warn("Received a payment for the unknown order with stripe session ID: {}", paymentSessionId);
            return;
        }
        var currentStatus = order.getStatus().getStatus();
        if (currentStatus == OrderStatusEnum.PAID) {
            return;
        }
        if (currentStatus != OrderStatusEnum.PENDING) {
            // TODO: refund the payment
            log.error("Order {} was paid in Stripe session {}, but its status is {} - it has to be refunded manually",
                    order.getId(), paymentSessionId, currentStatus);
            return;
        }

        order.setStatus(getOrderStatusEntityByName(OrderStatusEnum.PAID));
        var ticketPaidStatus = ticketService.getTicketStatusEntity(TicketStatusEnum.PAID);
        for (var ticket : order.getTickets()) {
            ticket.setTicketStatus(ticketPaidStatus);
            ticket.setReservedUntil(null);
        }
    }

    // Called by the webhook when the session has expired without a payment
    @Transactional
    public void markOrderAsExpired(String stripeSessionId) {
        var order = orderRepository.findByPaymentSessionIdForUpdate(stripeSessionId).orElse(null);
        if (order == null || order.getStatus().getStatus() != OrderStatusEnum.PENDING) {
            return;
        }

        order.setStatus(getOrderStatusEntityByName(OrderStatusEnum.EXPIRED));
        var ticketCancelledStatus = ticketService.getTicketStatusEntity(TicketStatusEnum.CANCELLED);
        for (var ticket : order.getTickets()) {
            ticket.setTicketStatus(ticketCancelledStatus);
            ticket.setReservedUntil(null);
        }
    }

    private void cancelPendingOrders(int userId) {
        var pendingOrders = orderRepository.findMultipleByUserIdAndStatus(userId,
                OrderStatusEnum.PENDING);
        if (pendingOrders.isEmpty()) {
            return;
        }
        var expiredStatus = getOrderStatusEntityByName(OrderStatusEnum.EXPIRED);
        for (var pendingOrder: pendingOrders) {
            if (pendingOrder.getPaymentSessionId() != null) {
                var sessionStatus = paymentProviderRegistry.get(pendingOrder.getPaymentProvider())
                        .expireSession(pendingOrder.getPaymentSessionId());
                if (sessionStatus == PaymentSessionStatus.COMPLETE) {
                    // This means that the payment has just been completed, therefore webhook will handle the order status change,
                    // so we must not create a new order.
                    throw new PaymentAlreadyInProgressException();
                }
            }
            // We only remove the link between the tickets and the order, but we leave the reservation of the tickets.
            for (var ticket : pendingOrder.getTickets()) {
                ticket.setOrder(null);
            }
            pendingOrder.setStatus(expiredStatus);
        }
        orderRepository.flush();
    }

    private String generateUserOrderNumber(int relatedUserId) {
        String generatedOrderNumber = null;
        while (generatedOrderNumber == null || orderRepository.existsByOrderNumberAndUserId(generatedOrderNumber, relatedUserId)) {
            generatedOrderNumber = userOrderNumberGenerator.generate();
        }
        return generatedOrderNumber;
    }

    OrderStatus getOrderStatusEntityByName(OrderStatusEnum orderStatusEnum) {
        return orderStatusRepository.findByStatus(orderStatusEnum).orElseThrow(()->new CannotFindOrderStatusEntityException(orderStatusEnum));
    }

    private OrderBillingDetails getUserBillingDetails(Long billingDetailsId, int userId) {
        var billingDetails = orderBillingDetailsRepository.findByIdWithUserData(billingDetailsId).orElseThrow(()-> {
            throw new OrderBillingDetailsNotFoundException(OrderBillingDetailsNotFoundException.OrderBillingDetailsNotFoundExceptionType.OWNER_RELATED,
                    billingDetailsId);
        });
        // Here we reply with the same message as we do not want to reveal ids of other users.
        if (billingDetails.getUser() == null || billingDetails.getUser().getId() != userId) {
            throw new OrderBillingDetailsNotFoundException(OrderBillingDetailsNotFoundException.OrderBillingDetailsNotFoundExceptionType.OWNER_RELATED,
                    billingDetailsId);
        }
        return billingDetails;
    }

    private String createProductNameForTicket(Ticket ticket,
                                              TicketService.GetTicketEventDataResult eventData
    ) {
        var eventTitle = eventData.relatedEvent()
                .getEventInformation()
                .getTitle();

        var section = eventData.relatedEventSection();

        if (eventData.relatedSeat() != null) {
            return "%s - %s - %s".formatted(
                    eventTitle,
                    section.getSeatedSection().getName(),
                    eventData.relatedSeat().getSeatNumber()
            );
        }

        return "%s - %s".formatted(
                eventTitle,
                section.getStandingSection().getName()
        );
    }

    private OrderBillingDetailsSnapshot toSnapshot(OrderBillingDetails orderBillingDetails) {
        return orderBillingDetailsMapper.toSnapshot(orderBillingDetails);
    }
}
