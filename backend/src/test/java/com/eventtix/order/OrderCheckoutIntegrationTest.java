package com.eventtix.order;

import com.eventtix.IntegrationTest;
import com.eventtix.event.entities.EventStatusEnum;
import com.eventtix.event.exceptions.EventStatusDoesNotAllowForNewTicketsException;
import com.eventtix.order.dtos.CheckoutResponse;
import com.eventtix.order.dtos.CreateOrderRequest;
import com.eventtix.order.entities.Order;
import com.eventtix.order.entities.OrderStatusEnum;
import com.eventtix.order.exceptions.TicketPriceMismatchException;
import com.eventtix.orderBillingDetails.entities.OrderBillingDetails;
import com.eventtix.orderBillingDetails.exceptions.OrderBillingDetailsNotFoundException;
import com.eventtix.payment.PaymentEventType;
import com.eventtix.payment.PaymentProviderType;
import com.eventtix.payment.PaymentSessionStatus;
import com.eventtix.payment.dtos.PaymentEvent;
import com.eventtix.payment.dtos.PaymentLineItemData;
import com.eventtix.payment.exceptions.PaymentAlreadyInProgressException;
import com.eventtix.payment.exceptions.PaymentProviderException;
import com.eventtix.ticket.TicketingIntegrationTestBase;
import com.eventtix.ticket.entities.TicketStatusEnum;
import com.eventtix.ticket.exceptions.CartEmptyException;
import com.eventtix.ticket.exceptions.ReservationExpiredException;
import com.eventtix.ticket.exceptions.ReservationHasBeenMadeBySomeoneElseException;
import com.eventtix.ticket.exceptions.SeatAlreadySoldException;
import com.eventtix.user.auth.AuthUserDetails;
import com.eventtix.user.entities.RoleEnum;
import com.eventtix.user.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checkout, payment confirmation (webhook) and order expiry scenarios.
 * The used payment provider is only a mock.
 */
@IntegrationTest
public class OrderCheckoutIntegrationTest extends TicketingIntegrationTestBase {
    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ReservationCleanupTask cleanupTask;
    @Autowired
    private MockMvc mockMvc;

    private OrderBillingDetails billing1;
    private OrderBillingDetails billing2;

    @BeforeEach
    void setUpBilling() {
        billing1 = createBillingDetails(user1);
        billing2 = createBillingDetails(user2);
    }

    private CheckoutResponse checkout(User user, OrderBillingDetails billing) {
        return orderService.checkout(new CreateOrderRequest(user.getId(), billing.getId()));
    }

    /**
     * user1: 1 seat (500 USD) + 2 standing (2 * 100 USD) = 700 USD
     */
    private CheckoutResponse user1ReservesAndChecksOut() {
        addSeatToCart(user1, seat(0));
        addStandingToCart(user1, 2);
        ticketService.startReservationOfUserCart(user1.getId());
        return checkout(user1, billing1);
    }

    private Order order(UUID id) {
        return orderRepository.findById(id).orElseThrow();
    }

    private OrderStatusEnum statusOf(UUID orderId) {
        flushAndClear();
        return order(orderId).getStatus().getStatus();
    }

    private void sendWebhook(Optional<PaymentEvent> parsedEvent) throws Exception {
        when(paymentProvider.parseWebhook(anyString(), anyMap())).thenReturn(parsedEvent);
        mockMvc.perform(post("/payments/webhook/stripe")
                        .header("Stripe-Signature", "sig")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());
    }

    private String sessionIdOf(UUID orderId) {
        return order(orderId).getPaymentSessionId();
    }

    private ResultActions getSuccessInfoAs(User user, String sessionId) throws Exception {
        return mockMvc.perform(get("/orders/by-session/{sessionId}", sessionId)
                .with(user(new AuthUserDetails("testUser", "password", RoleEnum.USER, user.getId()))));
    }

    private void markPaid(UUID orderId) {
        orderService.markOrderAsPaid(order(orderId).getPaymentSessionId());
    }

    private void markExpiredByWebhook(UUID orderId) {
        orderService.markOrderAsExpired(order(orderId).getPaymentSessionId());
    }

    private void setOrderExpiresAt(UUID orderId, Instant expiresAt) {
        var o = order(orderId);
        o.setExpiresAt(expiresAt);
        orderRepository.saveAndFlush(o);
    }

    // checkout
    @Test
    void shouldCreatePendingOrderAndExtendTicketReservationOnCheckout() {
        var response = user1ReservesAndChecksOut();

        assertThat(response.getCheckoutUrl()).startsWith("https://pay.test/");
        var order = order(response.getOrderId());
        assertThat(order.getStatus().getStatus()).isEqualTo(OrderStatusEnum.PENDING);
        assertThat(order.getUserOrderNumber()).startsWith("ET-");
        assertThat(order.getTotalPrice()).isEqualByComparingTo(new BigDecimal("700.00"));
        assertThat(order.getPaymentSessionId()).isEqualTo("cs_test_1");
        assertThat(order.getPaymentProvider()).isEqualTo(PaymentProviderType.STRIPE);
        assertThat(order.getBillingDetailsSnapshot().city()).isEqualTo("Warszawa");
        assertThat(order.getBillingDetailsSnapshot().userId()).isEqualTo(user1.getId());
        assertThat(order.getExpiresAt()).isEqualTo(response.getExpiresAt());

        assertThat(order.getTickets()).hasSize(3).allSatisfy(t -> {
            assertThat(t.getOrder().getId()).isEqualTo(order.getId());
            assertThat(t.getTicketStatus().getName()).isEqualTo(TicketStatusEnum.NOT_PAID);
            // held at least until the payment session ends (+ buffer)
            assertThat(t.getReservedUntil()).isAfterOrEqualTo(order.getExpiresAt());
        });
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void shouldSendOneLineItemPerTicketToPaymentProvider() {
        user1ReservesAndChecksOut();

        ArgumentCaptor<List<PaymentLineItemData>> captor = ArgumentCaptor.forClass((Class) List.class);
        verify(paymentProvider).createCheckoutSession(any(Order.class), captor.capture(),
                eq(billing1.getEmail()), any(Instant.class));
        var items = captor.getValue();
        assertThat(items).hasSize(3);
        assertThat(items).allSatisfy(i -> assertThat(i.quantity()).isEqualTo(1L));
        assertThat(items.stream().map(PaymentLineItemData::unitPrice).reduce(BigDecimal.ZERO, BigDecimal::add))
                .isEqualByComparingTo("700.00");
    }

    @Test
    void shouldRejectCheckoutWhenTicketsAreOnlyInCart() {
        addSeatToCart(user1, seat(0));

        assertThatThrownBy(() -> checkout(user1, billing1))
                .isInstanceOf(ReservationExpiredException.class);
    }

    @Test
    void shouldRejectCheckoutAfterReservationExpired() {
        addSeatToCart(user1, seat(0));
        ticketService.startReservationOfUserCart(user1.getId());
        expireReservationsOf(user1);

        assertThatThrownBy(() -> checkout(user1, billing1))
                .isInstanceOf(ReservationExpiredException.class);
    }

    @Test
    void shouldRejectCheckoutWithBillingDetailsOfAnotherUser() {
        addSeatToCart(user1, seat(0));
        ticketService.startReservationOfUserCart(user1.getId());

        assertThatThrownBy(() -> checkout(user1, billing2))
                .isInstanceOf(OrderBillingDetailsNotFoundException.class);
    }

    @Test
    void shouldRejectCheckoutWhenEventStoppedBeingActive() {
        addSeatToCart(user1, seat(0));
        ticketService.startReservationOfUserCart(user1.getId());
        var fresh = eventRepository.findById(event.getId()).orElseThrow();
        fresh.setEventStatus(eventService.getEventStatusEntity(EventStatusEnum.CANCELLED));
        eventRepository.saveAndFlush(fresh);

        assertThatThrownBy(() -> checkout(user1, billing1))
                .isInstanceOf(EventStatusDoesNotAllowForNewTicketsException.class);
    }

    @Test
    void shouldFailOnPriceChangeAndSucceedOnRetryWithNewPrice() {
        addStandingToCart(user1, 1);
        ticketService.startReservationOfUserCart(user1.getId());

        var fresh = eventRepository.findForTicketsManagementById(event.getId()).orElseThrow();
        fresh.getEventSections().stream()
                .filter(es -> es.getStandingSection() != null)
                .forEach(es -> es.setPrice(new BigDecimal("120.00")));
        eventRepository.saveAndFlush(fresh);

        assertThatThrownBy(() -> checkout(user1, billing1))
                .isInstanceOf(TicketPriceMismatchException.class);
        // ticket was refreshed to the new price, nothing was charged
        var ticket = ticketsOf(user1, TicketStatusEnum.NOT_PAID).getFirst();
        assertThat(ticket.getPrice()).isEqualByComparingTo("120.00");
        verify(paymentProvider, never()).createCheckoutSession(any(), any(), any(), any());

        var response = checkout(user1, billing1);
        assertThat(order(response.getOrderId()).getTotalPrice()).isEqualByComparingTo("120.00");
    }

    @Test
    void shouldBlockSeatAndStandingPlacesForOthersWhileOrderIsPending() {
        user1ReservesAndChecksOut();

        assertThatThrownBy(() -> addSeatToCart(user2, seat(0)))
                .isInstanceOf(ReservationHasBeenMadeBySomeoneElseException.class);
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY - 2L);
    }

    @Test
    void shouldReplacePendingOrderOnSecondCheckout() {
        var first = user1ReservesAndChecksOut();
        // user came back from Stripe via cancel_url
        var second = checkout(user1, billing1);

        assertThat(second.getOrderId()).isNotEqualTo(first.getOrderId());
        verify(paymentProvider).expireSession("cs_test_1");
        assertThat(statusOf(first.getOrderId())).isEqualTo(OrderStatusEnum.EXPIRED);
        var newOrder = order(second.getOrderId());
        assertThat(newOrder.getStatus().getStatus()).isEqualTo(OrderStatusEnum.PENDING);
        assertThat(newOrder.getTickets()).hasSize(3)
                .allSatisfy(t -> assertThat(t.getOrder().getId()).isEqualTo(second.getOrderId()));
    }

    @Test
    void shouldRejectSecondCheckoutWhenPreviousPaymentAlreadyCompleted() {
        var first = user1ReservesAndChecksOut();
        when(paymentProvider.expireSession(any())).thenReturn(PaymentSessionStatus.COMPLETE);

        assertThatThrownBy(() -> checkout(user1, billing1))
                .isInstanceOf(PaymentAlreadyInProgressException.class);
        assertThat(statusOf(first.getOrderId())).isEqualTo(OrderStatusEnum.PENDING);
    }

    // payment confirmation
    @Test
    void shouldMarkOrderAndTicketsAsPaid() {
        var response = user1ReservesAndChecksOut();

        markPaid(response.getOrderId());

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PAID);
        var paid = ticketsOf(user1, TicketStatusEnum.PAID);
        assertThat(paid).hasSize(3).allSatisfy(t -> assertThat(t.getReservedUntil()).isNull());
        assertThat(ticketsOf(user1, TicketStatusEnum.NOT_PAID)).isEmpty();
    }

    @Test
    void shouldKeepSeatAndStandingPlacesTakenAfterPayment() {
        var response = user1ReservesAndChecksOut();
        markPaid(response.getOrderId());
        flushAndClear();

        assertThatThrownBy(() -> addSeatToCart(user2, seat(0)))
                .isInstanceOf(SeatAlreadySoldException.class);
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY - 2L);

        // neither the cleanup task nor time changes anything
        cleanupTask.cleanup();
        flushAndClear();
        assertThat(ticketsOf(user1, TicketStatusEnum.PAID)).hasSize(3);
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY - 2L);
    }

    @Test
    void shouldMarkOrderAsPaidIdempotently() {
        var response = user1ReservesAndChecksOut();

        markPaid(response.getOrderId());
        markPaid(response.getOrderId());

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PAID);
        assertThat(ticketsOf(user1, TicketStatusEnum.PAID)).hasSize(3);
    }

    @Test
    void shouldIgnorePaymentForUnknownSession() {
        orderService.markOrderAsPaid("cs_unknown");
    }

    @Test
    void shouldNotPayAlreadyExpiredOrder() {
        var response = user1ReservesAndChecksOut();
        markExpiredByWebhook(response.getOrderId());
        flushAndClear();

        // late payment - has to be refunded manually (see TODO in service)
        markPaid(response.getOrderId());

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.EXPIRED);
        assertThat(ticketsOf(user1, TicketStatusEnum.PAID)).isEmpty();
    }

    @Test
    void shouldMarkOrderAsPaidOnPaidWebhook() throws Exception {
        var response = user1ReservesAndChecksOut();
        var sessionId = order(response.getOrderId()).getPaymentSessionId();
        when(paymentProvider.parseWebhook(anyString(), anyMap()))
                .thenReturn(Optional.of(new PaymentEvent(PaymentEventType.PAID, sessionId)));

        mockMvc.perform(post("/payments/webhook/stripe")
                        .header("Stripe-Signature", "sig")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PAID);
    }

    @Test
    void shouldExpireOrderOnExpiredWebhook() throws Exception {
        var response = user1ReservesAndChecksOut();
        var sessionId = order(response.getOrderId()).getPaymentSessionId();
        when(paymentProvider.parseWebhook(anyString(), anyMap()))
                .thenReturn(Optional.of(new PaymentEvent(PaymentEventType.EXPIRED, sessionId)));

        mockMvc.perform(post("/payments/webhook/stripe")
                        .header("Stripe-Signature", "sig")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.EXPIRED);
    }

    // order expiration
    @Test
    void shouldRemoveTicketsAndFreeAvailabilityWhenOrderExpired() {
        var response = user1ReservesAndChecksOut();

        markExpiredByWebhook(response.getOrderId());
        flushAndClear();

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.EXPIRED);
        assertThat(allTicketsOf(user1)).isEmpty();
        assertThat(order(response.getOrderId()).getTickets()).isEmpty();
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY);
    }

    @Test
    void shouldNotExpirePaidOrderOnExpiredWebhook() {
        var response = user1ReservesAndChecksOut();
        markPaid(response.getOrderId());

        markExpiredByWebhook(response.getOrderId());

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PAID);
        assertThat(ticketsOf(user1, TicketStatusEnum.PAID)).hasSize(3);
    }

    @Test
    void shouldAllowAnotherUserToBuySeatAfterOrderExpired() {
        var response = user1ReservesAndChecksOut();
        markExpiredByWebhook(response.getOrderId());
        flushAndClear();

        addSeatToCart(user2, seat(0));
        ticketService.startReservationOfUserCart(user2.getId());
        var response2 = checkout(user2, billing2);

        assertThat(order(response2.getOrderId()).getStatus().getStatus()).isEqualTo(OrderStatusEnum.PENDING);
    }

    /**
     * Expected behaviour: tickets of the expired order are gone, the user has to add them to the cart again.
     */
    @Test
    void shouldRequireAddingTicketsAgainAfterOrderExpired() {
        var first = user1ReservesAndChecksOut();
        markExpiredByWebhook(first.getOrderId());
        flushAndClear();

        assertThatThrownBy(() -> ticketService.startReservationOfUserCart(user1.getId()))
                .isInstanceOf(CartEmptyException.class);
    }

    @Test
    void shouldAllowSameUserToAddTicketsAgainAndCheckoutAfterOrderExpired() {
        var first = user1ReservesAndChecksOut();
        markExpiredByWebhook(first.getOrderId());
        flushAndClear();

        addSeatToCart(user1, seat(0));
        addStandingToCart(user1, 2);
        ticketService.startReservationOfUserCart(user1.getId());
        var second = checkout(user1, billing1);

        assertThat(second.getOrderId()).isNotEqualTo(first.getOrderId());
        assertThat(order(second.getOrderId()).getTickets()).hasSize(3);
    }

    @Test
    void shouldExpireUnpaidOrderWhenSessionExpired() {
        var response = user1ReservesAndChecksOut();

        orderService.expireOrderIfUnpaid(response.getOrderId());

        verify(paymentProvider).expireSession("cs_test_1");
        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.EXPIRED);
        assertThat(ticketsOf(user1, TicketStatusEnum.IN_CART)).isEmpty();
        assertThat(allTicketsOf(user1)).isEmpty();
    }

    @Test
    void shouldKeepOrderPendingWhenPaymentJustCompleted() {
        var response = user1ReservesAndChecksOut();
        when(paymentProvider.expireSession(any())).thenReturn(PaymentSessionStatus.COMPLETE);

        orderService.expireOrderIfUnpaid(response.getOrderId());

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PENDING);
        assertThat(ticketsOf(user1, TicketStatusEnum.NOT_PAID)).hasSize(3);
    }

    @Test
    void shouldNotCallProviderForPaidOrderOnExpiration() {
        var response = user1ReservesAndChecksOut();
        markPaid(response.getOrderId());

        orderService.expireOrderIfUnpaid(response.getOrderId());

        verify(paymentProvider, never()).expireSession(any());
        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PAID);
    }

    // cleanup task
    @Test
    void shouldExpireOverdueOrdersBeyondGracePeriodInCleanup() {
        var response = user1ReservesAndChecksOut();
        setOrderExpiresAt(response.getOrderId(), Instant.now().minus(5, ChronoUnit.MINUTES));

        cleanupTask.cleanup();

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.EXPIRED);
        assertThat(allTicketsOf(user1)).isEmpty();
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY);
    }

    @Test
    void shouldNotExpireOrdersWithinGracePeriodInCleanup() {
        var response = user1ReservesAndChecksOut();
        setOrderExpiresAt(response.getOrderId(), Instant.now().minus(10, ChronoUnit.SECONDS));

        cleanupTask.cleanup();

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PENDING);
        verify(paymentProvider, never()).expireSession(any());
    }

    @Test
    void shouldNotExpireOrderWithinPaymentWindowInCleanup() {
        var response = user1ReservesAndChecksOut();

        cleanupTask.cleanup();

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PENDING);
    }

    @Test
    void shouldNotExpirePaidOrdersInCleanup() {
        var response = user1ReservesAndChecksOut();
        markPaid(response.getOrderId());
        setOrderExpiresAt(response.getOrderId(), Instant.now().minus(1, ChronoUnit.HOURS));

        cleanupTask.cleanup();

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PAID);
        assertThat(ticketsOf(user1, TicketStatusEnum.PAID)).hasSize(3);
    }

    @Test
    void shouldRemoveExpiredReservationsThatNeverReachedCheckoutInCleanup() {
        addSeatToCart(user1, seat(0));
        ticketService.startReservationOfUserCart(user1.getId());
        expireReservationsOf(user1);

        cleanupTask.cleanup();
        flushAndClear();

        assertThat(allTicketsOf(user1)).isEmpty();
    }

    @Test
    void shouldKeepSeatAndStandingBlockedDuringGracePeriodAndBufferWindow() {
        var response = user1ReservesAndChecksOut();
        setOrderExpiresAt(response.getOrderId(), Instant.now().minus(10, ChronoUnit.SECONDS));

        cleanupTask.cleanup();
        flushAndClear();

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PENDING);
        assertThat(ticketsOf(user1, TicketStatusEnum.NOT_PAID)).hasSize(3);
        assertThatThrownBy(() -> addSeatToCart(user2, seat(0)))
                .isInstanceOf(ReservationHasBeenMadeBySomeoneElseException.class);
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY - 2L);
    }

    @Test
    void shouldNotReleaseTicketsAttachedToOrderInReleaseExpiredReservations() {
        var response = user1ReservesAndChecksOut();
        expireReservationsOf(user1);

        int released = ticketService.releaseExpiredReservations();
        flushAndClear();

        assertThat(released).isZero();
        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PENDING);
        assertThat(ticketsOf(user1, TicketStatusEnum.NOT_PAID)).hasSize(3);
        assertThat(ticketsOf(user1, TicketStatusEnum.IN_CART)).isEmpty();
    }

    // async payment methods (webhook)
    @Test
    void shouldKeepOrderPendingWhenCompletedWebhookIsNotPaidYetAndPayWhenAsyncConfirmationArrives() throws Exception {
        var response = user1ReservesAndChecksOut();
        var sessionId = sessionIdOf(response.getOrderId());

        // checkout.session.completed with payment_status=unpaid is mapped by the provider to "nothing to do"
        sendWebhook(Optional.empty());
        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PENDING);
        assertThat(ticketsOf(user1, TicketStatusEnum.NOT_PAID)).hasSize(3);

        // checkout.session.async_payment_succeeded
        sendWebhook(Optional.of(new PaymentEvent(PaymentEventType.PAID, sessionId)));
        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PAID);
        assertThat(ticketsOf(user1, TicketStatusEnum.PAID)).hasSize(3);
    }

    @Test
    void shouldExpireOrderAndFreeTicketsOnFailedWebhook() throws Exception {
        var response = user1ReservesAndChecksOut();

        sendWebhook(Optional.of(new PaymentEvent(PaymentEventType.FAILED, sessionIdOf(response.getOrderId()))));

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.EXPIRED);
        assertThat(allTicketsOf(user1)).isEmpty();
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY);
    }

    @Test
    void shouldNotExpirePaidOrderOnFailedWebhook() throws Exception {
        var response = user1ReservesAndChecksOut();
        markPaid(response.getOrderId());

        sendWebhook(Optional.of(new PaymentEvent(PaymentEventType.FAILED, sessionIdOf(response.getOrderId()))));

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PAID);
        assertThat(ticketsOf(user1, TicketStatusEnum.PAID)).hasSize(3);
    }

    // reconciliation - expiration safety net
    @Test
    void shouldMarkOrderAsPaidInsteadOfExpiringItWhenWebhookWasMissed() {
        var response = user1ReservesAndChecksOut();
        when(paymentProvider.getSessionOutcome("cs_test_1")).thenReturn(Optional.of(PaymentEventType.PAID));

        orderService.expireOrderIfUnpaid(response.getOrderId());

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PAID);
        assertThat(ticketsOf(user1, TicketStatusEnum.PAID)).hasSize(3)
                .allSatisfy(t -> assertThat(t.getReservedUntil()).isNull());
        verify(paymentProvider, never()).expireSession(any());
    }

    @Test
    void shouldReconcileMissedPaidWebhookInCleanupTask() {
        var response = user1ReservesAndChecksOut();
        setOrderExpiresAt(response.getOrderId(), Instant.now().minus(5, ChronoUnit.MINUTES));
        when(paymentProvider.getSessionOutcome("cs_test_1")).thenReturn(Optional.of(PaymentEventType.PAID));

        cleanupTask.cleanup();

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PAID);
        assertThat(ticketsOf(user1, TicketStatusEnum.PAID)).hasSize(3);
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY - 2L);
    }

    @Test
    void shouldStillExpireOrderWhenProviderReportsNoFinalOutcome() {
        var response = user1ReservesAndChecksOut();
        when(paymentProvider.getSessionOutcome(any())).thenReturn(Optional.empty());

        orderService.expireOrderIfUnpaid(response.getOrderId());

        verify(paymentProvider).expireSession("cs_test_1");
        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.EXPIRED);
    }

    // reconciliation - success page
    @Test
    void shouldReconcilePaidOrderWhenUserLandsOnSuccessPage() throws Exception {
        var response = user1ReservesAndChecksOut();
        var sessionId = sessionIdOf(response.getOrderId());
        when(paymentProvider.getSessionOutcome(sessionId)).thenReturn(Optional.of(PaymentEventType.PAID));

        // forces to load the order from the database again, therefore utilizing the Formula for ticketsCount
        flushAndClear();

        getSuccessInfoAs(user1, sessionId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.ticketsCount").value(3));

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PAID);
        assertThat(ticketsOf(user1, TicketStatusEnum.PAID)).hasSize(3);
    }

    @Test
    void shouldKeepOrderPendingOnSuccessPageWhenProviderHasNoFinalOutcome() throws Exception {
        var response = user1ReservesAndChecksOut();
        var sessionId = sessionIdOf(response.getOrderId());
        when(paymentProvider.getSessionOutcome(sessionId)).thenReturn(Optional.empty());

        getSuccessInfoAs(user1, sessionId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));

        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PENDING);
    }

    @Test
    void shouldNotBreakSuccessPageWhenProviderIsUnavailableDuringReconciliation() throws Exception {
        var response = user1ReservesAndChecksOut();
        var sessionId = sessionIdOf(response.getOrderId());
        when(paymentProvider.getSessionOutcome(sessionId)).thenThrow(new PaymentProviderException());

        getSuccessInfoAs(user1, sessionId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldNotAskProviderWhenAnotherUserOpensSuccessPage() throws Exception {
        var response = user1ReservesAndChecksOut();
        var sessionId = sessionIdOf(response.getOrderId());

        getSuccessInfoAs(user2, sessionId).andExpect(status().is4xxClientError());

        verify(paymentProvider, never()).getSessionOutcome(any());
        assertThat(statusOf(response.getOrderId())).isEqualTo(OrderStatusEnum.PENDING);
    }

    @Test
    void shouldNotAskProviderForAlreadyPaidOrderOnSuccessPage() throws Exception {
        var response = user1ReservesAndChecksOut();
        markPaid(response.getOrderId());

        getSuccessInfoAs(user1, sessionIdOf(response.getOrderId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));

        verify(paymentProvider, never()).getSessionOutcome(any());
    }
}
