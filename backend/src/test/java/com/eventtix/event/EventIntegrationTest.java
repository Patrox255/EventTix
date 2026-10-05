package com.eventtix.event;

import com.eventtix.IntegrationTest;
import com.eventtix.event.dtos.CreateEventInformationRequest;
import com.eventtix.event.dtos.CreateEventRequest;
import com.eventtix.event.dtos.CreateEventSectionRequest;
import com.eventtix.event.entities.*;
import com.eventtix.event.exceptions.OrganizerNotFoundException;
import com.eventtix.location.GeometryService;
import com.eventtix.location.LocationRepository;
import com.eventtix.location.entities.Location;
import com.eventtix.locationSectionSubdivision.LocationSectionSubdivisionRepository;
import com.eventtix.locationSectionSubdivision.SeatRepository;
import com.eventtix.locationSectionSubdivision.SeatedSectionRepository;
import com.eventtix.locationSectionSubdivision.StandingSectionRepository;
import com.eventtix.locationSectionSubdivision.entities.*;
import com.eventtix.locationSectionSubdivision.exceptions.NoLocationSubdivisionSectionFoundOfAnyTypeException;
import com.eventtix.user.RoleRepository;
import com.eventtix.user.UserRepository;
import com.eventtix.user.auth.AuthUserDetails;
import com.eventtix.user.entities.RoleEnum;
import com.eventtix.user.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
public class EventIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired private EventRepository eventRepository;
    @Autowired private LocationRepository locationRepository;
    @Autowired private LocationSectionSubdivisionRepository subdivisionRepository;
    @Autowired private OrganizerRepository organizerRepository;
    @Autowired private StandingSectionRepository standingSectionRepository;
    @Autowired private SeatedSectionRepository seatedSectionRepository;
    @Autowired private GeometryService geometryService;
    @Autowired private SeatRepository seatRepository;
    @Autowired private OrganizerMemberRoleRepository organizerMemberRoleRepository;

    private Location savedLocation;
    private LocationSectionSubdivision savedSubdivision;
    private Organizer savedOrganizer;
    private StandingSection savedStandingSection;
    private SeatedSection savedSeatedSection;
    private List<Seat> savedSeatedSectionSeats;
    private User savedUser;

    private static final String BASE_EVENT_TITLE = "Epic Concert";
    private static final Integer STANDING_SECTION_MAX_CAPACITY = 100;
    private static final Integer SEATED_SECTION_MAX_CAPACITY = 10;
    private static final String SAMPLE_USER_NAME = "testUser";
    private static final String SAMPLE_USER_PASSWORD = "password";
    private static final String SAMPLE_USER_EMAIL = "user@example.com";
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setUsername(SAMPLE_USER_NAME);
        user.setPassword(SAMPLE_USER_PASSWORD);
        user.setEmail(SAMPLE_USER_EMAIL);
        var userRole = roleRepository.findByName(RoleEnum.USER);
        if (userRole.isEmpty()) {
            throw new RuntimeException("Role USER not found in the database. Please ensure that the default roles are seeded.");
        }
        user.setRole(userRole.get());
        savedUser = userRepository.save(user);

        Organizer organizer = new Organizer();
        organizer.setName("Test Organizer");
        organizer.setSummary("Summary");
        OrganizerMember organizerMember = new OrganizerMember();
        var defaultOrganizerMemberRole = organizerMemberRoleRepository.findByName(OrganizerMemberRoleEnum.MEMBER);
        if (defaultOrganizerMemberRole.isEmpty()) {
            throw new RuntimeException("Default OrganizerMemberRole not found in the database. Please ensure that the default roles are seeded.");
        }
        organizerMember.setUser(savedUser);
        organizerMember.setMemberRole(defaultOrganizerMemberRole.get());
        organizer.addMember(organizerMember);
        savedOrganizer = organizerRepository.save(organizer);

        Location location = new Location();
        location.setName("Test Stadium");
        location.setCity("Test City");
        location.setAddress("Test Address");
        location.setPostalCode("00-000");
        location.setLocation(geometryService.createPoint(12.34, 56.78));
        savedLocation = locationRepository.save(location);

        LocationSectionSubdivision subdivision = new LocationSectionSubdivision();
        subdivision.setName("Base Layout");
        subdivision.setLocation(savedLocation);
        savedSubdivision = subdivisionRepository.save(subdivision);

        StandingSection standingSection = new StandingSection();
        standingSection.setName("Standing Section A");
        standingSection.setLocationSectionSubdivision(savedSubdivision);
        standingSection.setMaxCapacity(STANDING_SECTION_MAX_CAPACITY);
        savedStandingSection = standingSectionRepository.save(standingSection);

        SeatedSection seatedSection = new SeatedSection();
        seatedSection.setName("Seated Section A");
        seatedSection.setLocationSectionSubdivision(savedSubdivision);
        seatedSection.setGridDefinition(new GridDefinition(10, 10));

        for (int i=0; i<SEATED_SECTION_MAX_CAPACITY; i++) {
            Seat seat = new Seat();
            seat.setCoordinateX(i);
            seat.setCoordinateY(i);
            seat.setSeatNumber("Seat " + (i + 1));
            seatedSection.addSeat(seat);
        }
        savedSeatedSection = seatedSectionRepository.save(seatedSection);
        savedSeatedSectionSeats = seatedSection.getSeats().stream().toList();

    }

    private CreateEventRequest createValidBaseRequest() {
        CreateEventInformationRequest infoReq = new CreateEventInformationRequest();
        infoReq.setTitle(BASE_EVENT_TITLE);
        infoReq.setSummary("Best concert ever");
        infoReq.setDetailedDescription("Long description...");

        CreateEventSectionRequest sectionReq = new CreateEventSectionRequest();
        sectionReq.setPrice(new BigDecimal("150.00"));
        sectionReq.setStandingSectionId(savedStandingSection.getId());
        // not explicitly setting the maxTicketsNumber here, so it should default to the max capacity of the standing section.

        CreateEventSectionRequest seatedSectionReq = new CreateEventSectionRequest();
        seatedSectionReq.setPrice(new BigDecimal("200.00"));
        seatedSectionReq.setSeatedSectionId(savedSeatedSection.getId());

        CreateEventRequest request = new CreateEventRequest();
        request.setStartDatetime(Instant.now().plus(10, ChronoUnit.DAYS));
        request.setEndDatetime(Instant.now().plus(11, ChronoUnit.DAYS));
        request.setOrganizerId(savedOrganizer.getId());
        request.setLocationSectionSubdivisionId(savedSubdivision.getId());
        request.setEventInformation(infoReq);
        request.setEventSectionRequests(List.of(sectionReq, seatedSectionReq));

        return request;
    }

    @Test
    void shouldSuccessfullyCreateEventAndInheritMaxTicketsNumber() throws Exception {
        CreateEventRequest request = createValidBaseRequest();

        performCreateEventRequest(request, savedLocation.getId())
                .andExpect(status().isCreated());
        List<Event> events = eventRepository.findAll();
        assertEquals(1, events.size(), "Event should be saved in the database");

        Event savedEvent = events.getFirst();
        assertNotNull(savedEvent.getEventInformation());
        assertEquals(BASE_EVENT_TITLE, savedEvent.getEventInformation().getTitle());

        assertEquals(2, savedEvent.getEventSections().size());
        EventSection standingSectionEventSection = savedEvent.getEventSections().stream()
                .filter(es -> es.getStandingSection() != null)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Standing section event section should exist"));
        EventSection seatedSectionEventSection = savedEvent.getEventSections().stream()
                .filter(es -> es.getSeatedSection() != null)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Seated section event section should exist"));

        assertEquals(STANDING_SECTION_MAX_CAPACITY, standingSectionEventSection.getMaxTicketsNumber(), "Should inherit " + STANDING_SECTION_MAX_CAPACITY + " max tickets from StandingSection");
        assertEquals(SEATED_SECTION_MAX_CAPACITY, seatedSectionEventSection.getMaxTicketsNumber(), "Should inherit " + SEATED_SECTION_MAX_CAPACITY + " max tickets from SeatedSection");
    }

    @Test
    void shouldReturnBadRequestWhenSectionDoesNotExistInSubdivision() throws Exception {
        CreateEventRequest request = createValidBaseRequest();
        // Set a non-existent standing section ID to simulate the error condition
        request.getEventSectionRequests().get(0).setStandingSectionId(999L);

        performCreateEventRequest(request, savedLocation.getId())
                .andExpect(status().isBadRequest())
                .andExpect(result->assertInstanceOf(
                        NoLocationSubdivisionSectionFoundOfAnyTypeException.class,
                        result.getResolvedException()
                ));
    }

    @Test
    void shouldReturnBadRequestWhenOrganizerNotFound() throws Exception {
        CreateEventRequest request = createValidBaseRequest();
        request.setOrganizerId(UUID.randomUUID());

        performCreateEventRequest(request, savedLocation.getId())
                .andExpect(status().isBadRequest())
                .andExpect(result->assertInstanceOf(
                        OrganizerNotFoundException.class,
                        result.getResolvedException()
                ));
    }

    @Test
    void shouldReturnBadRequestWhenDatesAreInverted() throws Exception {
        CreateEventRequest request = createValidBaseRequest();
        // Invert the dates to simulate the error condition
        request.setStartDatetime(Instant.now().plus(10, ChronoUnit.DAYS));
        request.setEndDatetime(Instant.now().plus(5, ChronoUnit.DAYS));

        performCreateEventRequest(request, savedLocation.getId())
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenUserIsNotOrganizerMember() throws Exception {
        CreateEventRequest request = createValidBaseRequest();
        Integer nonMemberUserId = savedUser.getId()+1; // Assuming this user ID does not exist in the organizer's members

        performCreateEventRequest(request, savedLocation.getId(), nonMemberUserId)
                .andExpect(status().isForbidden());
    }
    // TODO: Checking whether minLeftTickets works correctly when looking up events (this has to be done after tickets implementation)

    private ResultActions performCreateEventRequest(CreateEventRequest request, UUID locationId) throws Exception {
        return performCreateEventRequest(request, locationId, null);
    }

    private ResultActions performCreateEventRequest(CreateEventRequest request, UUID locationId, Integer customUserId) throws Exception {
        AuthUserDetails mockCustomUser = new AuthUserDetails(
                "testUser",
                "password",
                RoleEnum.USER,
                customUserId != null ? customUserId : savedUser.getId()
        );

        return mockMvc.perform(post("/locations/{locationId}/events", locationId)
                .with(user(mockCustomUser))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }
}
