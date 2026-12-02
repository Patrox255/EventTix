package com.eventtix.generic;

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
import com.eventtix.location.entities.LocationManager;
import com.eventtix.locationSectionSubdivision.LocationSectionSubdivisionRepository;
import com.eventtix.locationSectionSubdivision.LocationSectionSubdivisionService;
import com.eventtix.locationSectionSubdivision.dtos.*;
import com.eventtix.locationSectionSubdivision.entities.Seat;
import com.eventtix.order.OrderRepository;
import com.eventtix.order.OrderStatusRepository;
import com.eventtix.order.UserOrderNumberGenerator;
import com.eventtix.order.entities.Order;
import com.eventtix.order.entities.OrderStatusEnum;
import com.eventtix.orderBillingDetails.OrderBillingDetailsMapper;
import com.eventtix.orderBillingDetails.entities.OrderBillingDetails;
import com.eventtix.payment.PaymentProviderType;
import com.eventtix.ticket.TicketStatusRepository;
import com.eventtix.ticket.entities.Ticket;
import com.eventtix.ticket.entities.TicketStatusEnum;
import com.eventtix.user.RoleRepository;
import com.eventtix.user.UserRepository;
import com.eventtix.user.UserService;
import com.eventtix.user.dtos.RegisterUserRequest;
import com.eventtix.user.entities.Role;
import com.eventtix.user.entities.RoleEnum;
import com.eventtix.user.entities.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DbSeeder implements CommandLineRunner {
    private final LocationRepository locationRepository;
    private final LocationSectionSubdivisionService subdivisionService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserService userService;
    private final GeometryService geometryService;
    private final LocationSectionSubdivisionRepository locationSectionSubdivisionRepository;
    private final OrganizerMemberRoleRepository organizerMemberRoleRepository;
    private final OrganizerRepository organizerRepository;
    private final EventService eventService;
    private final OrderRepository orderRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final TicketStatusRepository ticketStatusRepository;
    private final UserOrderNumberGenerator userOrderNumberGenerator;
    private final OrderBillingDetailsMapper orderBillingDetailsMapper;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            log.info("Database has already been initialized");
            return;
        }

        log.info("Initializing database with seed data...");

        List<User> users = createUsers();
        var adminUser = users.stream()
                .filter(u -> u.getRole().getName().toString().equals(RoleEnum.ADMIN.toString()))
                .findFirst()
                .orElse(null);
        if (adminUser == null) {
            throw new RuntimeException("Admin user was not created successfully");
        }

        createLocationWithSubdivisions(users.stream().map(User::getId).toList());
        createOrganizers(users);
        var events = createEvents(organizerRepository.findAll());
        createOrders(adminUser, events.getFirst());

        log.info("Database has been initialized");
    }

    private List<User> createUsers() {
        log.info("Creating users...");

        var adminRole = roleRepository.findByName(RoleEnum.ADMIN).orElseGet(() -> {
            Role role = new Role();
            role.setName(RoleEnum.ADMIN);
            return roleRepository.save(role);
        });
        var userRole = roleRepository.findByName(RoleEnum.USER).orElseGet(() -> {
            Role role = new Role();
            role.setName(RoleEnum.USER);
            return roleRepository.save(role);
        });

        RegisterUserRequest registerAdminRequest = new RegisterUserRequest();
        registerAdminRequest.setEmail("admin@eventtix.com");
        registerAdminRequest.setPassword("Admin123!");
        registerAdminRequest.setUsername("admin");
        registerAdminRequest.setConfirmPassword("Admin123!");

        RegisterUserRequest registerUserRequest = new RegisterUserRequest();
        registerUserRequest.setPassword("User123!");
        registerUserRequest.setUsername("user");
        registerUserRequest.setEmail("user@eventtix.com");
        registerUserRequest.setConfirmPassword("User123!");

        var requests = List.of(registerAdminRequest, registerUserRequest);
        var users = new ArrayList<User>();

        for (var request : requests) {
            var res = userService.registerUser(request, "");
            users.add(res.getUser());
        }

        var adminUser = users.getFirst();
        if (adminUser == null) {
            throw new RuntimeException("Admin user was not created successfully");
        }
        adminUser.setRole(adminRole);
        userRepository.save(adminUser);
        createOrderBillingDetails(users);
        return users;
    }

    private void createOrderBillingDetails(List<User> users) {
        log.info("Creating order billing details...");

        var admin = users.get(0);
        var user = users.get(1);

        var adminDetails = new OrderBillingDetails();
        adminDetails.setCity("Gliwice");
        adminDetails.setPostalCode("44-100");
        adminDetails.setStreet("Akademicka 5/12");
        adminDetails.setFirstName("Adam");
        adminDetails.setLastName("Nowak");
        adminDetails.setEmail("admin@eventtix.com");
        adminDetails.setPhoneNumber("+48500100200");
        adminDetails.setCountry("Poland");
        adminDetails.setState("Śląskie");

        admin.addOrderBillingDetails(adminDetails);
        admin.setDefaultOrderBillingDetails(adminDetails);

        var userDetails = new OrderBillingDetails();
        userDetails.setCity("Warszawa");
        userDetails.setPostalCode("00-001");
        userDetails.setStreet("Marszałkowska 10/5");
        userDetails.setFirstName("Jan");
        userDetails.setLastName("Kowalski");
        userDetails.setEmail("user@eventtix.com");
        userDetails.setPhoneNumber("+48500100201");
        userDetails.setCountry("PL");
        userDetails.setState("Mazowieckie");

        user.addOrderBillingDetails(userDetails);
        user.setDefaultOrderBillingDetails(userDetails);

        var companyDetails = new OrderBillingDetails();
        companyDetails.setCity("Kraków");
        companyDetails.setPostalCode("30-001");
        companyDetails.setStreet("Floriańska 15");
        companyDetails.setFirstName("Jan");
        companyDetails.setLastName("Kowalski");
        companyDetails.setEmail("user@eventtix.com");
        companyDetails.setPhoneNumber("+48500100201");
        companyDetails.setCountry("Poland");
        companyDetails.setState("Małopolskie");
        companyDetails.setCompanyName("Kowalski Software Sp. z o.o.");
        companyDetails.setTaxId("6781234567");

        user.addOrderBillingDetails(companyDetails);

        userRepository.saveAll(users);
    }

    private void createLocationWithSubdivisions(List<Integer> creatorsIds) {
        log.info("Creating location with subdivisions and seats...");

        Location location = new Location();
        location.setName("Silesian Stadium");
        location.setCity("Chorzów");
        location.setAddress("ul. Katowicka 10");
        location.setPostalCode("41-500");
        location.setLocation(geometryService.createPoint(18.975, 50.296));
        LocationManager locationManager = LocationManager.builder()
                .location(location)
                .user(userRepository.findById(creatorsIds.getFirst()).orElseThrow())
                .build();
        location.addLocationManager(locationManager);
        location = locationRepository.save(location);

        CreateLocationSectionSubdivisionRequest concertLayoutReq = new CreateLocationSectionSubdivisionRequest();
        concertLayoutReq.setLocationId(location.getId());
        concertLayoutReq.setName("Concert Layout (Main Stage)");
        concertLayoutReq.setGridDefinition(new GridDefinitionDto(50, 50));

        CreateStandingSectionRequest goldenCircleReq = new CreateStandingSectionRequest();
        goldenCircleReq.setName("Golden Circle - Standing Area");
        goldenCircleReq.setMaxCapacity(2000);
        var goldenCircleCells = generateGridCellDtos(0, 4, 0, 9);
        goldenCircleCells.add(new GridCellDto(6, 2));
        goldenCircleCells.add(new GridCellDto(6, 3));
        goldenCircleReq.setGridCells(goldenCircleCells);

        CreateSeatedSectionRequest concertStandsReq = new CreateSeatedSectionRequest();
        concertStandsReq.setName("Premium Stands");
        concertStandsReq.setGridCells(generateGridCellDtos(10, 19, 20, 24));
        concertStandsReq.setGridDefinition(new GridDefinitionDto(10, 5));

        concertStandsReq.setSeatRequests(generateSeats(10, 5));

        concertLayoutReq.setStandingSectionRequests(List.of(goldenCircleReq));
        concertLayoutReq.setSeatedSectionRequests(List.of(concertStandsReq));

        subdivisionService.createLocationSectionSubdivision(concertLayoutReq, creatorsIds.getFirst());

        CreateLocationSectionSubdivisionRequest matchLayoutReq = new CreateLocationSectionSubdivisionRequest();
        matchLayoutReq.setLocationId(location.getId());
        matchLayoutReq.setName("Match Layout (Football)");
        matchLayoutReq.setGridDefinition(new GridDefinitionDto(100, 100));

        CreateStandingSectionRequest ultrasSectionReq = new CreateStandingSectionRequest();
        ultrasSectionReq.setName("Ultras Section (Standing)");
        ultrasSectionReq.setMaxCapacity(5000);
        ultrasSectionReq.setGridCells(generateGridCellDtos(40, 59, 0, 9));

        CreateSeatedSectionRequest familyStandsReq = new CreateSeatedSectionRequest();
        familyStandsReq.setName("Family Sector");
        familyStandsReq.setGridCells(generateGridCellDtos(20, 34, 40, 54));
        familyStandsReq.setGridDefinition(new GridDefinitionDto(15, 15));
        familyStandsReq.setSeatRequests(generateSeats(15, 15));

        matchLayoutReq.setStandingSectionRequests(List.of(ultrasSectionReq));
        matchLayoutReq.setSeatedSectionRequests(List.of(familyStandsReq));

        subdivisionService.createLocationSectionSubdivision(matchLayoutReq, creatorsIds.get(1));
    }

    private List<Organizer> createOrganizers(List<User> users) {
        log.info("Creating organizers...");
        var defaultMemberRole = organizerMemberRoleRepository.findByName(OrganizerMemberRoleEnum.MEMBER)
                .orElseThrow(() -> new RuntimeException("OrganizerMemberRole not found"));

        Organizer org1 = new Organizer();
        org1.setName("Live Nation Poland");
        org1.setSummary("Największy promotor koncertowy");
        OrganizerMember m1 = new OrganizerMember();
        m1.setUser(users.get(0));
        m1.setMemberRole(defaultMemberRole);
        org1.addMember(m1);
        organizerRepository.save(org1);

        Organizer org2 = new Organizer();
        org2.setName("PZPN");
        org2.setSummary("Polski Związek Piłki Nożnej");
        OrganizerMember m2 = new OrganizerMember();
        m2.setUser(users.get(1));
        m2.setMemberRole(defaultMemberRole);
        org2.addMember(m2);
        organizerRepository.save(org2);

        return List.of(org1, org2);
    }

    private List<Event> createEvents(List<Organizer> organizers) {
        log.info("Creating sample events...");

        var location = locationRepository.findByName("Silesian Stadium").orElseThrow(() -> new RuntimeException("Location not found"));
        var subdivisions = locationSectionSubdivisionRepository.findAll();
        var concertLayout = subdivisions.stream().filter(s -> s.getName().contains("Concert")).findFirst().orElseThrow();
        var matchLayout = subdivisions.stream().filter(s -> s.getName().contains("Match")).findFirst().orElseThrow();

        var liveNation = organizers.get(0);
        var pzpn = organizers.get(1);

        CreateEventRequest concertReq = new CreateEventRequest();
        concertReq.setEventStatusEnum(EventStatusEnum.ACTIVE);
        concertReq.setStartDatetime(Instant.now().plus(30, ChronoUnit.DAYS));
        concertReq.setEndDatetime(Instant.now().plus(30, ChronoUnit.DAYS).plus(4, ChronoUnit.HOURS));
        concertReq.setOrganizerId(liveNation.getId());
        concertReq.setLocationSectionSubdivisionId(concertLayout.getId());

        CreateEventInformationRequest concertInfo = new CreateEventInformationRequest();
        concertInfo.setTitle("Coldplay - Music Of The Spheres");
        concertInfo.setSummary("Wielki koncert zespołu Coldplay w Polsce!");
        concertInfo.setDetailedDescription("Trasa Music Of The Spheres World Tour nareszcie w Polsce. Zobacz niesamowite wizualizacje, fajerwerki i posłuchaj największych hitów na żywo.");
        concertReq.setEventInformation(concertInfo);

        var standingConcert = concertLayout.getStandingSections().iterator().next();
        var seatedConcert = concertLayout.getSeatedSections().iterator().next();

        CreateEventSectionRequest goldenCircleReq = new CreateEventSectionRequest();
        goldenCircleReq.setStandingSectionId(standingConcert.getId());
        goldenCircleReq.setPrice(new BigDecimal("499.00"));

        CreateEventSectionRequest premiumStandsReq = new CreateEventSectionRequest();
        premiumStandsReq.setSeatedSectionId(seatedConcert.getId());
        premiumStandsReq.setPrice(new BigDecimal("350.00"));

        concertReq.setEventSectionRequests(List.of(goldenCircleReq, premiumStandsReq));

        var concertEvent = eventService.createEvent(concertReq, location.getId(), liveNation.getOrganizerMembers().stream().findFirst().get().getUser().getId());

        CreateEventRequest matchReq = new CreateEventRequest();
        matchReq.setStartDatetime(Instant.now().plus(14, ChronoUnit.DAYS));
        matchReq.setEndDatetime(Instant.now().plus(14, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS));
        matchReq.setOrganizerId(pzpn.getId());
        matchReq.setLocationSectionSubdivisionId(matchLayout.getId());

        CreateEventInformationRequest matchInfo = new CreateEventInformationRequest();
        matchInfo.setTitle("Polska vs Niemcy");
        matchInfo.setSummary("Mecz towarzyski przed Mistrzostwami Świata");
        matchInfo.setDetailedDescription("Wielkie starcie. Kup bilet już teraz i wspieraj Reprezentację Polski!");
        matchReq.setEventInformation(matchInfo);

        var standingMatch = matchLayout.getStandingSections().iterator().next();
        var seatedMatch = matchLayout.getSeatedSections().iterator().next();

        CreateEventSectionRequest ultrasReq = new CreateEventSectionRequest();
        ultrasReq.setStandingSectionId(standingMatch.getId());
        ultrasReq.setPrice(new BigDecimal("120.00"));

        CreateEventSectionRequest familyReq = new CreateEventSectionRequest();
        familyReq.setSeatedSectionId(seatedMatch.getId());
        familyReq.setPrice(new BigDecimal("220.00"));

        matchReq.setEventSectionRequests(List.of(ultrasReq, familyReq));
        var matchEvent = eventService.createEvent(matchReq, location.getId(), pzpn.getOrganizerMembers().stream().findFirst().get().getUser().getId());
        return List.of(concertEvent, matchEvent);
    }

    private void createOrders(User buyer, Event concertEvent) {
        log.info("Creating sample orders...");

        var paidOrderStatus = orderStatusRepository.findByStatus(OrderStatusEnum.PAID).orElseThrow();
        var pendingOrderStatus = orderStatusRepository.findByStatus(OrderStatusEnum.PENDING).orElseThrow();
        var expiredOrderStatus = orderStatusRepository.findByStatus(OrderStatusEnum.EXPIRED).orElseThrow();
        var refundedOrderStatus = orderStatusRepository.findByStatus(OrderStatusEnum.REFUNDED).orElseThrow();

        var paidTicketStatus = ticketStatusRepository.findByName(TicketStatusEnum.PAID).orElseThrow();
        var notPaidTicketStatus = ticketStatusRepository.findByName(TicketStatusEnum.NOT_PAID).orElseThrow();
        var refundedTicketStatus = ticketStatusRepository.findByName(TicketStatusEnum.REFUNDED).orElseThrow();

        var standingEventSection = concertEvent.getEventSections().stream()
                .filter(es -> es.getStandingSection() != null)
                .findFirst()
                .orElseThrow();
        var seatedEventSection = concertEvent.getEventSections().stream()
                .filter(es -> es.getSeatedSection() != null)
                .findFirst()
                .orElseThrow();

        List<Seat> availableSeats = new ArrayList<>(seatedEventSection.getSeatedSection().getSeats());
        int seatCursor = 0;

        var billingSnapshot = orderBillingDetailsMapper.toSnapshot(buyer.getDefaultOrderBillingDetails());
        Set<String> usedOrderNumbers = new HashSet<>();
        List<Order> orders = new ArrayList<>();

        for (int i = 0; i < 20; i++) {
            Order order = new Order();
            order.setUser(buyer);
            order.setBillingDetailsSnapshot(billingSnapshot);
            order.setPaymentProvider(PaymentProviderType.STRIPE);
            order.setPaymentSessionId("cs_seed_" + (i + 1));

            String orderNumber;
            do {
                orderNumber = userOrderNumberGenerator.generate();
            } while (!usedOrderNumbers.add(orderNumber));
            order.setUserOrderNumber(orderNumber);

            // 14 PAID, 3 REFUNDED, 2 EXPIRED, 1 PENDING
            OrderStatusEnum statusEnum;
            if (i < 14) {
                statusEnum = OrderStatusEnum.PAID;
            } else if (i < 17) {
                statusEnum = OrderStatusEnum.REFUNDED;
            } else if (i < 19) {
                statusEnum = OrderStatusEnum.EXPIRED;
            } else {
                statusEnum = OrderStatusEnum.PENDING;
            }

            order.setStatus(switch (statusEnum) {
                case PAID -> paidOrderStatus;
                case REFUNDED -> refundedOrderStatus;
                case EXPIRED -> expiredOrderStatus;
                case PENDING -> pendingOrderStatus;
            });

            // For pending ones we set the expiration to 7 days in the future, therefore they will be considered active and not expired yet.
            order.setExpiresAt(statusEnum == OrderStatusEnum.PENDING
                    ? Instant.now().plus(7, ChronoUnit.DAYS)
                    : Instant.now().minus(20 - i, ChronoUnit.HOURS));

            List<Ticket> tickets = new ArrayList<>();
            if (statusEnum != OrderStatusEnum.EXPIRED) {
                int ticketsInOrder = (i % 4) + 1;
                BigDecimal discount = (i % 3 == 0) ? new BigDecimal("0.10") : BigDecimal.ZERO;

                for (int t = 0; t < ticketsInOrder; t++) {
                    Ticket ticket = new Ticket();
                    ticket.setUser(buyer);
                    ticket.setEvent(concertEvent);
                    ticket.setOrder(order);
                    ticket.setDiscount(discount);

                    // Only the first ticket in even orders gets a seat assigned, the rest are standing tickets.
                    if (t == 0 && i % 2 == 0 && seatCursor < availableSeats.size()) {
                        ticket.setSeat(availableSeats.get(seatCursor++));
                        ticket.setPrice(seatedEventSection.getPrice());
                    } else {
                        ticket.setStandingSection(standingEventSection.getStandingSection());
                        ticket.setPrice(standingEventSection.getPrice());
                    }

                    switch (statusEnum) {
                        case PAID -> {
                            ticket.setTicketStatus(paidTicketStatus);
                            ticket.setQrToken(UUID.randomUUID().toString());
                        }
                        case REFUNDED -> ticket.setTicketStatus(refundedTicketStatus);
                        case PENDING -> {
                            ticket.setTicketStatus(notPaidTicketStatus);
                            ticket.setReservedUntil(order.getExpiresAt().plus(5, ChronoUnit.MINUTES));
                        }
                        default -> {
                        }
                    }

                    tickets.add(ticket);
                }
                order.setTotalPrice(Ticket.getTotalEffectivePriceForTickets(tickets));
            } else {
                order.setTotalPrice(standingEventSection.getPrice());
            }

            order.setTickets(tickets);
            orders.add(order);
        }

        orderRepository.saveAll(orders);
    }

    private List<GridCellDto> generateGridCellDtos(int startX, int endX, int startY, int endY) {
        List<GridCellDto> cells = new ArrayList<>();
        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                cells.add(new GridCellDto(x, y));
            }
        }
        return cells;
    }

    private List<CreateSeatRequest> generateSeats(int gridWidth, int gridHeight) {
        List<CreateSeatRequest> seats = new ArrayList<>();
        for (int x = 0; x < gridWidth; x++) {
            for (int y = 0; y < gridHeight; y++) {
                CreateSeatRequest seat = new CreateSeatRequest();
                seat.setCoordinateX(x);
                seat.setCoordinateY(y);

                // Here we rely purely on automatic seat number generation
                seat.setSeatNumber(null);

                seats.add(seat);
            }
        }
        return seats;
    }
}
