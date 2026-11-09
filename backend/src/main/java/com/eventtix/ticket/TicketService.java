package com.eventtix.ticket;

import com.eventtix.event.EventRepository;
import com.eventtix.event.EventService;
import com.eventtix.event.entities.Event;
import com.eventtix.event.entities.EventSection;
import com.eventtix.event.entities.EventStatusEnum;
import com.eventtix.event.exceptions.EventNotFoundException;
import com.eventtix.event.exceptions.EventStatusDoesNotAllowForNewTicketsException;
import com.eventtix.event.exceptions.SeatNotFoundWithinEventSectionsException;
import com.eventtix.event.exceptions.StandingSectionNotFoundWithinEventSectionsException;
import com.eventtix.locationSectionSubdivision.entities.Seat;
import com.eventtix.locationSectionSubdivision.entities.StandingSection;
import com.eventtix.order.OrderService;
import com.eventtix.ticket.dtos.CreateTicketRequest;
import com.eventtix.ticket.dtos.TicketDto;
import com.eventtix.ticket.entities.Ticket;
import com.eventtix.ticket.entities.TicketStatus;
import com.eventtix.ticket.entities.TicketStatusEnum;
import com.eventtix.ticket.exceptions.*;
import com.eventtix.user.exceptions.CouldNotFindRelatedUserEntityUponAuthException;
import com.eventtix.user.UserRepository;
import com.eventtix.user.entities.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;
    private final TicketMapper ticketMapper;
    private final EventRepository eventRepository;
    private final EventService eventService;
    private final TicketStatusRepository ticketStatusRepository;
    private final UserRepository userRepository;

    public void addTicketToCart(CreateTicketRequest request, int userId) {
        // We block only incoming tickets if a user has already claimed a specific seat. In case of standing section it
        // is possible to buy two tickets.
        if (request.getSeatId() != null && ticketRepository.hasUserATicketForSeat(request.getEventId(), request.getSeatId(), userId)) {
            throw new UserAlreadyHaveSuchTicketInTheCart(request);
        }

        var ticketEventData = getTicketEventData(request.getEventId(), request.getStandingSectionId(), request.getSeatId());
        var relatedEvent = ticketEventData.relatedEvent();
        var relatedEventSection = ticketEventData.relatedEventSection();

        var relatedUser = userRepository.findById(userId).orElseThrow(CouldNotFindRelatedUserEntityUponAuthException::new);

        var mappedTicket = ticketMapper.toEntity(request);
        var ticketStatus = getTicketStatusEntity(TicketStatusEnum.IN_CART);

        var ticketAvailabilityCheckResult = checkWhetherEventTicketIsAvailable(request.getStandingSectionId(), request.getSeatId(), relatedEvent);
        if (ticketAvailabilityCheckResult.seat() != null) {
            mappedTicket.setSeat(ticketAvailabilityCheckResult.seat());
        } else if (ticketAvailabilityCheckResult.standingSection() != null) {
            mappedTicket.setStandingSection(ticketAvailabilityCheckResult.standingSection());
        }
        mappedTicket.setTicketStatus(ticketStatus);
        mappedTicket.setUser(relatedUser);
        mappedTicket.setEvent(relatedEvent);
        mappedTicket.setPrice(relatedEventSection.getPrice());
        mappedTicket.setDiscount(relatedEventSection.getDiscount());
        ticketRepository.save(mappedTicket);
    }

    public record GetTicketEventDataResult(Event relatedEvent, EventSection relatedEventSection, Seat relatedSeat) {}
    // Only pass the relatedEvent parameter if you have already fetched it from the database but using the repository method
    // which provides event sections data.
    public GetTicketEventDataResult getTicketEventData(UUID eventId, Long standingSectionId, Long seatId, Event relatedEvent) {
        if (relatedEvent == null) {
            var relatedEventRes = eventRepository.findForTicketsManagementById(eventId);
            if (relatedEventRes.isEmpty()) {
                throw new EventNotFoundException(eventId);
            }
            relatedEvent = relatedEventRes.get();
        }

        if (seatId == null && standingSectionId == null) {
            throw new ProvideEitherStandingSectionOrSeatToTicketException();
        }
        // Here we check whether the event status allows for new tickets to be added to the cart. If not, we throw an
        // exception with a message containing the title of the event that does not allow for new tickets.
        eventService.checkEventStatusForNewTicket(relatedEvent.getId());

        var relatedEventSection = relatedEvent.getEventSections().stream()
                .filter(section->section.matches(standingSectionId, seatId))
                .findFirst()
                .orElseThrow(TicketRelatedEventSectionNotFoundException::new);
        if (!relatedEventSection.getActive()) {
            throw new TicketRelatedEventSectionInactiveException(
                    relatedEventSection.getSeatedSection() != null ? relatedEventSection.getSeatedSection().getName() :
                            relatedEventSection.getStandingSection().getName()
            );
        }
        Seat relatedSeat = null;
        if (seatId != null) {
            relatedSeat = relatedEventSection.getSeatedSection() != null ? relatedEventSection.getSeatedSection().getSeats().stream()
                    .filter(seat -> seat.getId().equals(seatId))
                    .findFirst()
                    .orElse(null) : null;
        }
        return new GetTicketEventDataResult(relatedEvent, relatedEventSection, relatedSeat);
    }
    public GetTicketEventDataResult getTicketEventData(UUID eventId, Long standingSectionId, Long seatId) {
        return getTicketEventData(eventId, standingSectionId, seatId, null);
    }

    public List<TicketDto> getTicketsInUserCart(int userId) {
        var relatedUser = userRepository.findById(userId).orElseThrow(CouldNotFindRelatedUserEntityUponAuthException::new);
        var ticketsInCart = ticketRepository.findByUserIdAndTicketStatus_Name_ForTicketDto(relatedUser.getId(), TicketStatusEnum.IN_CART);
        return ticketsInCart.stream()
                .map(ticketMapper::toDto)
                .toList();
    }

    @Transactional
    public void startReservationOfUserCart(int userId) {
        // We lock the event row in the database to prevent other transactions from modifying it while finish the
        // whole transaction.
        var userCartTicketsByEventIdMap = getUserCartTicketsByEventIdMap(
                userId, GetUserCartTicketsByEventIdMapRetrievedEventType.BASIC_EVENT_ONLY_FOR_LOCKING);

        for (var entry: userCartTicketsByEventIdMap.entrySet()) {
            var eventId = entry.getKey();
            var tickets = entry.getValue().tickets();
            checkWhetherDesiredEventTicketsAreAvailable(eventId, tickets);
        }
        var ticketsInCart = userCartTicketsByEventIdMap.values().stream()
                .flatMap(entry -> entry.tickets().stream())
                .toList();

        var notPaidStatus = getTicketStatusEntity(TicketStatusEnum.NOT_PAID);
        for (var ticket : ticketsInCart) {
            ticket.setTicketStatus(notPaidStatus);
            ticket.setReservedUntil(Instant.now().plus(OrderService.ORDER_AND_TICKET_RESERVATION_DURATION));
            ticketRepository.save(ticket);
        }
    }

    public record GetUserCartTicketsByEventIdMapEntry(List<Ticket> tickets, Event relatedEvent) {}
    public enum GetUserCartTicketsByEventIdMapRetrievedEventType {
        EVENT_WITH_SECTIONS_DATA,
        BASIC_EVENT_ONLY_FOR_LOCKING
    }
    public LinkedHashMap<UUID, GetUserCartTicketsByEventIdMapEntry> getUserCartTicketsByEventIdMap(int userId,
                   GetUserCartTicketsByEventIdMapRetrievedEventType eventType,
                   User relatedUser) {
        if (relatedUser == null) {
            relatedUser = userRepository.findById(userId).orElseThrow(CouldNotFindRelatedUserEntityUponAuthException::new);
        }
        var ticketsInCart = ticketRepository.findByUserIdAndTicketStatus_Name(relatedUser.getId(), TicketStatusEnum.IN_CART);

        if (ticketsInCart.isEmpty()) {
            throw new CartEmptyException();
        }

        return groupTicketsByEventId(eventType, ticketsInCart);
    }

    private LinkedHashMap<UUID, GetUserCartTicketsByEventIdMapEntry> groupTicketsByEventId(GetUserCartTicketsByEventIdMapRetrievedEventType eventType,
                                                                                           List<Ticket> ticketsInCart) {
        var ticketsByEventId = ticketsInCart.stream()
                .collect(Collectors.groupingBy(ticket -> ticket.getEvent().getId()));
        var sortedEventIds = ticketsByEventId.keySet().stream().sorted().toList();
        LinkedHashMap<UUID, GetUserCartTicketsByEventIdMapEntry> res = new LinkedHashMap<>();
        for (var eventId : sortedEventIds) {
            Event relatedEvent = null;
            if (eventType == GetUserCartTicketsByEventIdMapRetrievedEventType.BASIC_EVENT_ONLY_FOR_LOCKING)
                relatedEvent = eventRepository.findByIdForUpdate(eventId).orElseThrow(()->new EventNotFoundException(eventId));
            else if (eventType == GetUserCartTicketsByEventIdMapRetrievedEventType.EVENT_WITH_SECTIONS_DATA)
                relatedEvent = eventRepository.findForTicketsManagementById(eventId).orElseThrow(()->new EventNotFoundException(eventId));
            res.put(eventId, new GetUserCartTicketsByEventIdMapEntry(
                    ticketsByEventId.get(eventId), relatedEvent
            ));
        }
        return res;
    }

    public LinkedHashMap<UUID, GetUserCartTicketsByEventIdMapEntry> getUserCartTicketsByEventIdMap(int userId,
                                                                                                   GetUserCartTicketsByEventIdMapRetrievedEventType eventType)
    {
        return getUserCartTicketsByEventIdMap(userId, eventType, null);
    }

    // This method is used by the order checkout, the tickets received here have already been reserved using startReservationOfUserCart
    // method, however these tickets are not attached to the order yet, so we need to check whether they are still not expired.
    public LinkedHashMap<UUID, GetUserCartTicketsByEventIdMapEntry> getUserReservedTicketsByEventIdMap(User relatedUser) {
        var reservedTickets = ticketRepository.findUserActiveReservedTicketsWithoutOrder(
                relatedUser.getId(), TicketStatusEnum.NOT_PAID, Instant.now());
        if (reservedTickets.isEmpty()) {
            throw new ReservationExpiredException();
        }
        return groupTicketsByEventId(GetUserCartTicketsByEventIdMapRetrievedEventType.EVENT_WITH_SECTIONS_DATA,
                reservedTickets);
    }

    private record EventTicketsAvailabilityCheckResult(StandingSection standingSection, Seat seat) {}
    // Sections map should be passed to avoid multiple queries for the same event sections data when checking
    // multiple tickets for the same event.
    private EventTicketsAvailabilityCheckResult checkWhetherEventTicketIsAvailable(Long relatedStandingSectionId, Long relatedSeatId,
                                                                                   Event relatedEvent,
                                                                                   EventService.EventSectionRelatedSectionsMap eventSectionsMapping) {
        if (eventSectionsMapping == null) {
            eventSectionsMapping = eventService.getEventSectionRelatedSectionsMap(relatedEvent);
        }

        if (relatedStandingSectionId != null) {
            var standingSection = checkWhetherEventStandingSectionTicketsAreAvailable(eventSectionsMapping, relatedStandingSectionId, relatedEvent);
            return new EventTicketsAvailabilityCheckResult(standingSection, null);
        } else if (relatedSeatId != null) {
            var seat = checkWhetherEventSeatTicketsAreAvailable(eventSectionsMapping, relatedSeatId, relatedEvent);
            return new EventTicketsAvailabilityCheckResult(null, seat);
        }
        return null;
    }
    private EventTicketsAvailabilityCheckResult checkWhetherEventTicketIsAvailable(Long relatedStandingSectionId, Long relatedSeatId,
                                                                                   Event relatedEvent) {
        return checkWhetherEventTicketIsAvailable(relatedStandingSectionId, relatedSeatId, relatedEvent, null);
    }

    private StandingSection checkWhetherEventStandingSectionTicketsAreAvailable(EventService.EventSectionRelatedSectionsMap eventSectionsMap,
                                                                                Long standingSectionId, Event relatedEvent) {
        var relatedStandingSection = eventSectionsMap.getStandingSectionById(standingSectionId);
        if (relatedStandingSection == null) {
            throw new StandingSectionNotFoundWithinEventSectionsException(standingSectionId);
        }

        var availableTicketsCount = eventService.getEventStandingSectionAvailableTickets(relatedEvent, relatedStandingSection.getId());
        if (availableTicketsCount <= 0) {
            throw new ReservationHasBeenMadeBySomeoneElseException(relatedStandingSection);
        }
        return relatedStandingSection;
    }

    private Seat checkWhetherEventSeatTicketsAreAvailable(EventService.EventSectionRelatedSectionsMap eventSectionsMap,
                                                          Long seatId, Event relatedEvent) {
        var relatedSeat = eventSectionsMap.seatedSectionsMap().entrySet()
                .stream()
                .flatMap(entry -> entry.getValue().getSeats().stream())
                .filter(seat -> seat.getId().equals(seatId))
                .findFirst()
                .orElseThrow(() -> new SeatNotFoundWithinEventSectionsException(seatId));

        var hasTheSeatBeenReserved = ticketRepository.hasTheSeatBeenReserved(relatedEvent.getId(), relatedSeat.getId(),
                TicketStatusEnum.PAID, TicketStatusEnum.NOT_PAID, Instant.now());
        if (hasTheSeatBeenReserved) {
            throw new ReservationHasBeenMadeBySomeoneElseException(relatedSeat);
        }

        return relatedSeat;
    }

    public void checkWhetherDesiredEventTicketsAreAvailable(UUID eventId, List<Ticket> tickets) {
        var relatedEvent = eventRepository.findForTicketsManagementById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));
        var eventSectionsMapping = eventService.getEventSectionRelatedSectionsMap(relatedEvent);

        var ticketEventIds = tickets.stream().map(ticket -> ticket.getEvent().getId()).distinct().toList();
        var listOfEventsNotAllowingForNewTickets = eventRepository.getTitlesOfEventsNotAllowingForNewTicketsByEventIds(
                ticketEventIds, EventStatusEnum.ACTIVE);
        if (!listOfEventsNotAllowingForNewTickets.isEmpty()) {
            throw new EventStatusDoesNotAllowForNewTicketsException(listOfEventsNotAllowingForNewTickets.getFirst());
        }

        var seatedSectionTickets = tickets.stream().filter(ticket -> ticket.getSeat() != null).toList();
        for (var seatedSectionTicket : seatedSectionTickets) {
            checkWhetherEventTicketIsAvailable(
                    null, seatedSectionTicket.getSeat().getId(),
                    relatedEvent, eventSectionsMapping);
        }

        // As we are checking the availability of multiple tickets at once, we have to make sure that the number of
        // available tickets for each standing section is enough for all the tickets in the request.
        var standingSectionTickets = tickets.stream().filter(ticket -> ticket.getStandingSection() != null).toList();
        standingSectionTickets.stream()
                .collect(Collectors.groupingBy(t->t.getStandingSection().getId(), Collectors.counting()))
                .forEach((sectionId, count) -> {
                    var availableTicketsCount = eventService.getEventStandingSectionAvailableTickets(relatedEvent, sectionId);
                    if (availableTicketsCount < count) {
                        var relatedStandingSection = eventSectionsMapping.getStandingSectionById(sectionId);
                        throw new ReservationHasBeenMadeBySomeoneElseException(relatedStandingSection);
                    }
                });
    }

    public TicketStatus getTicketStatusEntity(TicketStatusEnum ticketStatusEnum) {
        return ticketStatusRepository.findByName(ticketStatusEnum).orElseThrow(()->new TicketStatusNotFoundException(ticketStatusEnum));
    }

    public void removeTicketFromCart(UUID ticketId, int userId) {
        ticketRepository.deleteByIdAndUserIdAndTicketStatus_Name(ticketId, userId, TicketStatusEnum.IN_CART);
    }
}
