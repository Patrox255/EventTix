package com.eventtix.order;

import com.eventtix.event.entities.EventSection;
import com.eventtix.order.dtos.CreateOrderRequest;
import com.eventtix.order.entities.Order;
import com.eventtix.order.exceptions.TicketPriceMismatchException;
import com.eventtix.ticket.TicketRepository;
import com.eventtix.ticket.TicketService;
import com.eventtix.ticket.entities.Ticket;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final UserOrderNumberGenerator userOrderNumberGenerator;
    private final TicketService ticketService;
    private final TicketRepository ticketRepository;

    private record TicketPriceMismatchData(Ticket ticket, EventSection relatedEventSection, BigDecimal expectedPrice, BigDecimal actualPrice) {}
    @Transactional
    public void checkout(@Valid CreateOrderRequest request) {
        // Automatically here happens the check whether the user has tickets in their cart, and if not, a CartEmptyException is thrown.
        var userCartTicketsByEventIdMap = ticketService.getUserCartTicketsByEventIdMap(
                request.getUserId(), TicketService.GetUserCartTicketsByEventIdMapRetrievedEventType.EVENT_WITH_SECTIONS_DATA);

        HashMap<Ticket, EventSection> ticketToRelatedEventSectionMap = new HashMap<>();
        for (var entry : userCartTicketsByEventIdMap.entrySet()) {
            var tickets = entry.getValue().tickets();
            for (var ticket : tickets) {
                var relatedEvent = entry.getValue().relatedEvent();
                // Here also happens the check whether the event is active as well as the related section.
                var res = ticketService.getTicketEventData(ticket.getEvent().getId(), ticket.getSeat().getId(),
                        ticket.getStandingSection().getId(), relatedEvent);
                ticketToRelatedEventSectionMap.put(ticket, res.relatedEventSection());
            }
        }

        List<TicketPriceMismatchData> ticketPriceMismatchDataList = new ArrayList<>();
        for (var entry : ticketToRelatedEventSectionMap.entrySet()) {
            var ticket = entry.getKey();
            var relatedEventSection = entry.getValue();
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

        // TODO: Implement the logic to create an order, associate tickets with the order, and handle payment processing.
    }
}
