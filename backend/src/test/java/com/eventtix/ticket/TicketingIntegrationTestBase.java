package com.eventtix.ticket;

import com.eventtix.event.EventRepository;
import com.eventtix.event.EventService;
import com.eventtix.event.OrganizerMemberRoleRepository;
import com.eventtix.event.OrganizerRepository;
import com.eventtix.event.dtos.CreateEventInformationRequest;
import com.eventtix.event.dtos.CreateEventRequest;
import com.eventtix.event.dtos.CreateEventSectionRequest;
import com.eventtix.event.entities.*;
import com.eventtix.location.GeometryService;
import com.eventtix.location.LocationRepository;
import com.eventtix.location.entities.Location;
import com.eventtix.locationSectionSubdivision.LocationSectionSubdivisionRepository;
import com.eventtix.locationSectionSubdivision.SeatedSectionRepository;
import com.eventtix.locationSectionSubdivision.StandingSectionRepository;
import com.eventtix.locationSectionSubdivision.entities.*;
import com.eventtix.orderBillingDetails.OrderBillingDetailsRepository;
import com.eventtix.orderBillingDetails.entities.OrderBillingDetails;
import com.eventtix.payment.*;
import com.eventtix.payment.dtos.PaymentSessionResult;
import com.eventtix.ticket.dtos.CreateTicketRequest;
import com.eventtix.ticket.entities.Ticket;
import com.eventtix.ticket.entities.TicketStatusEnum;
import com.eventtix.user.RoleRepository;
import com.eventtix.user.UserRepository;
import com.eventtix.user.entities.RoleEnum;
import com.eventtix.user.entities.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Common fixture for the ticket reservation and checkout integration tests.
 * <p>
 * World created before each test (everything lives in the test transaction, which is rolled back after the test):
 * - 3 users (user1 is also the member of the organizer),
 * - 1 ACTIVE event with a standing section (capacity 3, price 100) and a seated section (3 seats, price 500),
 * - a mocked payment provider (no real Stripe calls).
 * <p>
 * Subclasses should be annotated with @IntegrationTest.
 */
public abstract class TicketingIntegrationTestBase {
    protected static final BigDecimal STANDING_PRICE = new BigDecimal("100.00");
    protected static final BigDecimal SEAT_PRICE = new BigDecimal("500.00");
    protected static final int STANDING_CAPACITY = 3;
    protected static final int SEATS_COUNT = 3;

    @Autowired
    protected TicketService ticketService;
    @Autowired
    protected TicketRepository ticketRepository;
    @Autowired
    protected EventService eventService;
    @Autowired
    protected EventRepository eventRepository;
    @Autowired
    protected UserRepository userRepository;
    @Autowired
    protected RoleRepository roleRepository;
    @Autowired
    protected OrganizerRepository organizerRepository;
    @Autowired
    protected OrganizerMemberRoleRepository organizerMemberRoleRepository;
    @Autowired
    protected LocationRepository locationRepository;
    @Autowired
    protected LocationSectionSubdivisionRepository subdivisionRepository;
    @Autowired
    protected StandingSectionRepository standingSectionRepository;
    @Autowired
    protected SeatedSectionRepository seatedSectionRepository;
    @Autowired
    protected OrderBillingDetailsRepository orderBillingDetailsRepository;
    @Autowired
    protected GeometryService geometryService;
    @Autowired
    protected PaymentProperties paymentProperties;
    @Autowired
    protected EntityManager entityManager;

    // The registry is mocked so the tests do not depend on whether Stripe is configured in the "test" profile.
    @MockitoBean
    protected PaymentProviderRegistry paymentProviderRegistry;
    protected final PaymentProvider paymentProvider = mock(PaymentProvider.class);
    private final AtomicInteger sessionCounter = new AtomicInteger(0);

    protected User user1;
    protected User user2;
    protected User user3;
    protected Event event;
    protected StandingSection standingSection;
    protected SeatedSection seatedSection;
    protected List<Seat> seatList;
    private String suffix;

    @BeforeEach
    protected void baseSetUp() {
        suffix = UUID.randomUUID().toString().substring(0, 8);

        user1 = createUser("buyer1");
        user2 = createUser("buyer2");
        user3 = createUser("buyer3");

        var memberRole = organizerMemberRoleRepository.findByName(OrganizerMemberRoleEnum.MEMBER).orElseThrow();
        Organizer organizer = new Organizer();
        organizer.setName("Organizer " + suffix);
        organizer.setSummary("Summary");
        OrganizerMember member = new OrganizerMember();
        member.setUser(user1);
        member.setMemberRole(memberRole);
        organizer.addMember(member);
        organizer = organizerRepository.save(organizer);

        Location location = new Location();
        location.setName("Arena " + suffix);
        location.setCity("City");
        location.setAddress("Street 1");
        location.setPostalCode("00-000");
        location.setLocation(geometryService.createPoint(12.0, 50.0));
        location = locationRepository.save(location);

        LocationSectionSubdivision subdivision = new LocationSectionSubdivision();
        subdivision.setName("Layout " + suffix);
        subdivision.setLocation(location);
        subdivision = subdivisionRepository.save(subdivision);

        StandingSection standing = new StandingSection();
        standing.setName("Standing " + suffix);
        standing.setMaxCapacity(STANDING_CAPACITY);
        standing.setLocationSectionSubdivision(subdivision);
        standingSection = standingSectionRepository.save(standing);

        SeatedSection seated = new SeatedSection();
        seated.setName("Seated " + suffix);
        seated.setLocationSectionSubdivision(subdivision);
        seated.setGridDefinition(new GridDefinition(5, 5));
        for (int i = 0; i < SEATS_COUNT; i++) {
            Seat seat = new Seat();
            seat.setCoordinateX(i % 5);
            seat.setCoordinateY(i / 5);
            seat.setSeatNumber("A" + i);
            seated.addSeat(seat);
        }
        seatedSection = seatedSectionRepository.save(seated);
        seatList = new ArrayList<>(seatedSection.getSeats());

        CreateEventInformationRequest info = new CreateEventInformationRequest();
        info.setTitle("Grand Test Event " + suffix);
        info.setSummary("Summary");
        info.setDetailedDescription("Description");

        CreateEventSectionRequest standingReq = new CreateEventSectionRequest();
        standingReq.setStandingSectionId(standingSection.getId());
        standingReq.setPrice(STANDING_PRICE);

        CreateEventSectionRequest seatedReq = new CreateEventSectionRequest();
        seatedReq.setSeatedSectionId(seatedSection.getId());
        seatedReq.setPrice(SEAT_PRICE);

        CreateEventRequest req = new CreateEventRequest();
        req.setStartDatetime(Instant.now().plus(5, ChronoUnit.DAYS));
        req.setEndDatetime(Instant.now().plus(6, ChronoUnit.DAYS));
        req.setOrganizerId(organizer.getId());
        req.setLocationSectionSubdivisionId(subdivision.getId());
        req.setEventStatusEnum(EventStatusEnum.ACTIVE);
        req.setEventInformation(info);
        req.setEventSectionRequests(List.of(standingReq, seatedReq));
        event = eventService.createEvent(req, location.getId(), user1.getId());

        stubPaymentProvider();
    }

    private void stubPaymentProvider() {
        when(paymentProvider.getType()).thenReturn(PaymentProviderType.STRIPE);
        when(paymentProviderRegistry.getActive()).thenReturn(paymentProvider);
        when(paymentProviderRegistry.get(any())).thenReturn(paymentProvider);
        when(paymentProvider.createCheckoutSession(any(), anyList(), any(), any())).thenAnswer(invocation -> {
            int n = sessionCounter.incrementAndGet();
            return new PaymentSessionResult("cs_test_" + n, "https://pay.test/cs_test_" + n);
        });
        when(paymentProvider.expireSession(any())).thenReturn(PaymentSessionStatus.EXPIRED);
    }

    protected Seat seat(int index) {
        return seatList.get(index);
    }

    protected void addSeatToCart(User user, Seat seat) {
        var req = new CreateTicketRequest();
        req.setEventId(event.getId());
        req.setSeatId(seat.getId());
        ticketService.addTicketToCart(req, user.getId());
    }

    protected void addStandingToCart(User user, int quantity) {
        for (int i = 0; i < quantity; i++) {
            var req = new CreateTicketRequest();
            req.setEventId(event.getId());
            req.setStandingSectionId(standingSection.getId());
            ticketService.addTicketToCart(req, user.getId());
        }
    }

    protected List<Ticket> ticketsOf(User user, TicketStatusEnum status) {
        return ticketRepository.findByUserIdAndTicketStatus_Name(user.getId(), status);
    }

    /**
     * Free tickets left in the standing section (only paid and reserved not paid tickets count)
     */
    protected long standingAvailable() {
        var fresh = eventRepository.findForTicketsManagementById(event.getId()).orElseThrow();
        return eventService.getEventStandingSectionCurrentTicketsStats(
                fresh,
                standingSection.getId()
        ).availableTicketsCount();
    }

    /**
     * All tickets of the user regardless of their status (IN_CART, NOT_PAID, PAID, ...).
     */
    protected List<Ticket> allTicketsOf(User user) {
        return Arrays.stream(TicketStatusEnum.values())
                .flatMap(status -> ticketsOf(user, status).stream())
                .toList();
    }

    /**
     * Free places left in the whole event.
     */
    protected long eventAvailable() {
        var fresh = eventRepository.findForTicketsManagementById(event.getId()).orElseThrow();
        return eventService.getEventAvailableTickets(fresh);
    }

    /**
     * Simulates the passing of reservation window for all NOT_PAID tickets of the user
     */
    protected void expireReservationsOf(User user) {
        var tickets = ticketsOf(user, TicketStatusEnum.NOT_PAID);
        tickets.forEach(t -> t.setReservedUntil(Instant.now().minus(1, ChronoUnit.MINUTES)));
        ticketRepository.saveAllAndFlush(tickets);
    }

    protected void markTicketPaid(Ticket ticket) {
        ticket.setTicketStatus(ticketService.getTicketStatusEntity(TicketStatusEnum.PAID));
        ticket.setReservedUntil(null);
        ticketRepository.saveAndFlush(ticket);
    }

    protected void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private User createUser(String name) {
        User u = new User();
        u.setUsername(name + "_" + suffix);
        u.setEmail(name + "_" + suffix + "@test.com");
        u.setPassword("pass");
        u.setRole(roleRepository.findByName(RoleEnum.USER).orElseThrow());
        return userRepository.save(u);
    }

    protected OrderBillingDetails createBillingDetails(User user) {
        OrderBillingDetails d = new OrderBillingDetails();
        d.setCity("Warszawa");
        d.setPostalCode("00-001");
        d.setStreet("Marszalkowska 10/5");
        d.setFirstName("Jan");
        d.setLastName("Kowalski");
        d.setEmail("billing_" + user.getId() + "@test.com");
        d.setPhoneNumber("+48500100201");
        d.setCountry("PL");
        d.setState("Mazowieckie");
        d.setUser(user);
        return orderBillingDetailsRepository.save(d);
    }
}
