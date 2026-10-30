package com.eventtix.ticket;

import com.eventtix.IntegrationTest;
import com.eventtix.event.EventRepository;
import com.eventtix.event.EventService;
import com.eventtix.event.OrganizerMemberRoleRepository;
import com.eventtix.event.OrganizerRepository;
import com.eventtix.event.dtos.CreateEventInformationRequest;
import com.eventtix.event.dtos.CreateEventRequest;
import com.eventtix.event.dtos.CreateEventSectionRequest;
import com.eventtix.event.entities.Event;
import com.eventtix.event.entities.EventStatusEnum;
import com.eventtix.event.entities.Organizer;
import com.eventtix.event.entities.OrganizerMember;
import com.eventtix.event.entities.OrganizerMemberRoleEnum;
import com.eventtix.location.GeometryService;
import com.eventtix.location.LocationRepository;
import com.eventtix.location.entities.Location;
import com.eventtix.locationSectionSubdivision.LocationSectionSubdivisionRepository;
import com.eventtix.locationSectionSubdivision.SeatedSectionRepository;
import com.eventtix.locationSectionSubdivision.StandingSectionRepository;
import com.eventtix.locationSectionSubdivision.entities.GridDefinition;
import com.eventtix.locationSectionSubdivision.entities.LocationSectionSubdivision;
import com.eventtix.locationSectionSubdivision.entities.Seat;
import com.eventtix.locationSectionSubdivision.entities.SeatedSection;
import com.eventtix.locationSectionSubdivision.entities.StandingSection;
import com.eventtix.ticket.dtos.CreateTicketRequest;
import com.eventtix.ticket.dtos.TicketDto;
import com.eventtix.ticket.entities.Ticket;
import com.eventtix.ticket.entities.TicketStatusEnum;
import com.eventtix.ticket.exceptions.ReservationHasBeenMadeBySomeoneElseException;
import com.eventtix.user.RoleRepository;
import com.eventtix.user.UserRepository;
import com.eventtix.user.entities.RoleEnum;
import com.eventtix.user.entities.User;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.transaction.TestTransaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@IntegrationTest
@RequiredArgsConstructor
public class TicketIntegrationTest {
    private final TicketService ticketService;
    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final EventService eventService;
    private final LocationRepository locationRepository;
    private final LocationSectionSubdivisionRepository subdivisionRepository;
    private final OrganizerRepository organizerRepository;
    private final StandingSectionRepository standingSectionRepository;
    private final SeatedSectionRepository seatedSectionRepository;
    private final GeometryService geometryService;
    private final OrganizerMemberRoleRepository organizerMemberRoleRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;

    private User user1;
    private User user2;
    private Event event;
    private StandingSection standingSection;
    private Seat goldenSeat;
    private String uniqueSuffix;

    private String generateUnique(String base) {
        return base + "_" + uniqueSuffix;
    }

    @BeforeEach
    void setUp() {
        // Due to manipulating the @Transactional behavior in the test, we need to ensure that no constraints are violated
        // when creating entities.
        uniqueSuffix = UUID.randomUUID().toString().substring(0,8);
        var userRole = roleRepository.findByName(RoleEnum.USER).orElseThrow();

        user1 = new User();
        user1.setUsername(generateUnique("buyer1"));
        user1.setEmail(generateUnique("buyer1@test.com"));
        user1.setPassword("pass");
        user1.setRole(userRole);
        user1 = userRepository.save(user1);

        user2 = new User();
        user2.setUsername(generateUnique("buyer2"));
        user2.setEmail(generateUnique("buyer2@test.com"));
        user2.setPassword("pass");
        user2.setRole(userRole);
        user2 = userRepository.save(user2);

        var organizerRole = organizerMemberRoleRepository.findByName(OrganizerMemberRoleEnum.MEMBER).orElseThrow();
        Organizer organizer = new Organizer();
        organizer.setName(generateUnique("Test Organizer"));
        organizer.setSummary("Test Organizer Summary");
        OrganizerMember member = new OrganizerMember();
        member.setUser(user1);
        member.setMemberRole(organizerRole);
        organizer.addMember(member);
        organizer = organizerRepository.save(organizer);

        Location location = new Location();
        location.setName(generateUnique("Arena"));
        location.setCity("City");
        location.setAddress("Street 1");
        location.setPostalCode("00-000");
        location.setLocation(geometryService.createPoint(12.0, 50.0));
        location = locationRepository.save(location);

        LocationSectionSubdivision subdivision = new LocationSectionSubdivision();
        subdivision.setName(generateUnique("Standard Layout"));
        subdivision.setLocation(location);
        subdivision = subdivisionRepository.save(subdivision);

        // Standing section with only 2 tickets available
        standingSection = new StandingSection();
        standingSection.setName(generateUnique("Main Standing Area"));
        standingSection.setMaxCapacity(2);
        standingSection.setLocationSectionSubdivision(subdivision);
        standingSection = standingSectionRepository.save(standingSection);

        // Seated section with a single golden seat
        SeatedSection seatedSection = new SeatedSection();
        seatedSection.setName(generateUnique("VIP Seat"));
        seatedSection.setLocationSectionSubdivision(subdivision);
        seatedSection.setGridDefinition(new GridDefinition(5, 5));

        goldenSeat = new Seat();
        goldenSeat.setCoordinateX(0);
        goldenSeat.setCoordinateY(0);
        goldenSeat.setSeatNumber(generateUnique("A1"));
        seatedSection.addSeat(goldenSeat);
        seatedSection = seatedSectionRepository.save(seatedSection);
        goldenSeat = seatedSection.getSeats().iterator().next();

        CreateEventRequest req = new CreateEventRequest();
        req.setStartDatetime(Instant.now().plus(5, ChronoUnit.DAYS));
        req.setEndDatetime(Instant.now().plus(6, ChronoUnit.DAYS));
        req.setOrganizerId(organizer.getId());
        req.setLocationSectionSubdivisionId(subdivision.getId());

        CreateEventInformationRequest infoReq = new CreateEventInformationRequest();
        infoReq.setTitle(generateUnique("Grand Test Event"));
        infoReq.setSummary("Short summary");
        infoReq.setDetailedDescription("Detailed description of the grand test event.");
        req.setEventInformation(infoReq);

        CreateEventSectionRequest standReq = new CreateEventSectionRequest();
        standReq.setStandingSectionId(standingSection.getId());
        standReq.setPrice(BigDecimal.valueOf(100));

        CreateEventSectionRequest seatReq = new CreateEventSectionRequest();
        seatReq.setSeatedSectionId(seatedSection.getId());
        seatReq.setPrice(BigDecimal.valueOf(500));

        req.setEventSectionRequests(List.of(standReq, seatReq));
        event = eventService.createEvent(req, location.getId(), user1.getId());
        var activeEventStatus = eventService.getEventStatusEntity(EventStatusEnum.ACTIVE);

        event.setEventStatus(activeEventStatus);
        eventRepository.save(event);

        // As we are using @Transactional for the test class, we need to force a commit to ensure that the data is
        // persisted and visible to other threads, which will be utilized in the concurrency booking test.
        TestTransaction.flagForCommit();
        TestTransaction.end();
        TestTransaction.start();
    }

    @AfterEach
    void tearDown() {
        // As we used the approach of forcing a commit in the @BeforeEach method, we need to ensure that the database
        // is cleaned up after each test to maintain isolation between tests.
        jdbcTemplate.execute("TRUNCATE TABLE ticket, event_section, event, event_information, organizer_member, organizer, \"user\" CASCADE");
    }

    @Test
    void shouldPreventDoubleBookingOfSameSeatConcurrently() throws Exception {
        CreateTicketRequest req1 = new CreateTicketRequest();
        req1.setEventId(event.getId());
        req1.setSeatId(goldenSeat.getId());

        CreateTicketRequest req2 = new CreateTicketRequest();
        req2.setEventId(event.getId());
        req2.setSeatId(goldenSeat.getId());

        ticketService.addTicketToCart(req1, user1.getId());
        ticketService.addTicketToCart(req2, user2.getId());

        // Commiting the transactions of adding tickets to cart to ensure that both users have their tickets in the cart
        // before starting the reservation process.
        TestTransaction.flagForCommit();
        TestTransaction.end();
        TestTransaction.start();

        CountDownLatch latch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);

        AtomicReference<Exception> thread1Exception = new AtomicReference<>();
        AtomicReference<Exception> thread2Exception = new AtomicReference<>();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        executor.submit(() -> {
            try {
                latch.await();
                ticketService.startReservationOfUserCart(user1.getId());
            } catch (Exception e) {
                thread1Exception.set(e);
            } finally {
                doneLatch.countDown();
            }
        });

        executor.submit(() -> {
            try {
                latch.await();
                ticketService.startReservationOfUserCart(user2.getId());
            } catch (Exception e) {
                thread2Exception.set(e);
            } finally {
                doneLatch.countDown();
            }
        });

        latch.countDown();
        doneLatch.await(5, TimeUnit.SECONDS);

        boolean user1Succeeded = thread1Exception.get() == null;
        boolean user2Succeeded = thread2Exception.get() == null;

        boolean user1FailedCorrectly = thread1Exception.get() instanceof ReservationHasBeenMadeBySomeoneElseException;
        boolean user2FailedCorrectly = thread2Exception.get() instanceof ReservationHasBeenMadeBySomeoneElseException;

        assertNotEquals(user1Succeeded, user2Succeeded, "Only one user should succeed in reserving the seat.");
        assertTrue(user1FailedCorrectly || user2FailedCorrectly, "One of the users should fail with ReservationHasBeenMadeBySomeoneElseException.");
    }

    @Test
    void shouldAllowBookingIfPreviousReservationExpired() {
        CreateTicketRequest req1 = new CreateTicketRequest();
        req1.setEventId(event.getId());
        req1.setSeatId(goldenSeat.getId());

        ticketService.addTicketToCart(req1, user1.getId());
        ticketService.startReservationOfUserCart(user1.getId());

        List<Ticket> u1Tickets = ticketRepository.findByUserIdAndTicketStatus_Name(user1.getId(), TicketStatusEnum.NOT_PAID);
        assertEquals(1, u1Tickets.size());

        Ticket ticket = u1Tickets.getFirst();
        ticket.setReservedUntil(Instant.now().minus(15, ChronoUnit.MINUTES));
        ticketRepository.save(ticket);

        CreateTicketRequest req2 = new CreateTicketRequest();
        req2.setEventId(event.getId());
        req2.setSeatId(goldenSeat.getId());

        ticketService.addTicketToCart(req2, user2.getId());

        assertDoesNotThrow(() -> {
            ticketService.startReservationOfUserCart(user2.getId());
        });

        List<Ticket> u2Tickets = ticketRepository.findByUserIdAndTicketStatus_Name(user2.getId(), TicketStatusEnum.NOT_PAID);
        assertEquals(1, u2Tickets.size());
    }

    @Test
    void shouldFailWhenCartHasMoreStandingTicketsThanAvailable() {
        // GIVEN: Standing section has only 2 tickets available, but user1 adds 5 tickets to cart
        for (int i = 0; i < 5; i++) {
            CreateTicketRequest req = new CreateTicketRequest();
            req.setEventId(event.getId());
            req.setStandingSectionId(standingSection.getId());
            ticketService.addTicketToCart(req, user1.getId());
        }

        List<TicketDto> cart = ticketService.getTicketsInUserCart(user1.getId());
        assertEquals(5, cart.size());

        Exception exception = assertThrows(ReservationHasBeenMadeBySomeoneElseException.class, () -> {
            ticketService.startReservationOfUserCart(user1.getId());
        });

        assertTrue(exception.getMessage().contains("already been fully reserved"));
    }
}