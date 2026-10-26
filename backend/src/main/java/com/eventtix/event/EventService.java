package com.eventtix.event;

import com.eventtix.event.dtos.*;
import com.eventtix.event.entities.Event;
import com.eventtix.event.entities.EventInformation;
import com.eventtix.event.entities.EventSection;
import com.eventtix.event.entities.Organizer;
import com.eventtix.event.exceptions.EventNotFoundException;
import com.eventtix.event.exceptions.OrganizerNotFoundException;
import com.eventtix.event.exceptions.UserDoesNotBelongToAnOrganizerException;
import com.eventtix.generic.PageableHelper;
import com.eventtix.generic.dtos.PageableResponse;
import com.eventtix.location.GeometryService;
import com.eventtix.location.LocationRepository;
import com.eventtix.location.exceptions.LocationNotFoundException;
import com.eventtix.locationSectionSubdivision.LocationSectionSubdivisionRepository;
import com.eventtix.locationSectionSubdivision.SeatedSectionRepository;
import com.eventtix.locationSectionSubdivision.StandingSectionRepository;
import com.eventtix.locationSectionSubdivision.entities.SeatedSection;
import com.eventtix.locationSectionSubdivision.entities.StandingSection;
import com.eventtix.locationSectionSubdivision.exceptions.LocationSectionSubdivisionNotFoundException;
import com.eventtix.locationSectionSubdivision.exceptions.NoLocationSubdivisionSectionFoundOfAnyTypeException;
import com.eventtix.tickets.TicketsRepository;
import com.eventtix.user.auth.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository eventRepository;
    private final LocationRepository locationRepository;
    private final LocationSectionSubdivisionRepository locationSectionSubdivisionRepository;
    private final OrganizerRepository organizerRepository;
    private final EventMapper eventMapper;
    private final SeatedSectionRepository seatedSectionRepository;
    private final StandingSectionRepository standingSectionRepository;
    private final GeometryService geometryService;
    private final AuthService authService;
    private final TicketsRepository ticketsRepository;

    @Transactional
    public Event createEvent(CreateEventRequest request, UUID providedLocationId, Integer userId) {
        var relatedLocation = locationRepository.findById(providedLocationId)
                .orElseThrow(()-> new LocationNotFoundException(providedLocationId));
        var relatedLocationSubdivision = locationSectionSubdivisionRepository.getLocationSectionSubdivisionById(request.getLocationSectionSubdivisionId())
                .orElseThrow(()->new LocationSectionSubdivisionNotFoundException(request.getLocationSectionSubdivisionId()));
        var relatedOrganizer = organizerRepository.findById(request.getOrganizerId())
                .orElseThrow(()->new OrganizerNotFoundException(request.getOrganizerId()));
        if (!organizerRepository.isUserIdOneOfTheOrganizerMembers(relatedOrganizer.getId(), userId)) {
            throw new UserDoesNotBelongToAnOrganizerException(true, relatedOrganizer.getId(), userId);
        }
        var event = eventMapper.toEntity(request);
        event.setLocation(relatedLocation);
        event.setLocationSectionSubdivision(relatedLocationSubdivision);
        var eventInformation = createEventInformation(request.getEventInformation(), relatedOrganizer);
        event.setEventInformation(eventInformation);

        var eventSectionRelatedSectionsMap = getEventSectionRelatedSectionsMap(request.getEventSectionRequests(),
                relatedLocationSubdivision.getId());

        var locationSectionSubdivisionId = relatedLocationSubdivision.getId();
        var eventSections = request.getEventSectionRequests().stream()
                .map(sectionRequest ->
                    createEventSection(sectionRequest, locationSectionSubdivisionId, eventSectionRelatedSectionsMap)
                )
                .toList();
        eventSections.forEach(event::addEventSection);

        event.recalculateMaxCapacity();
        event = eventRepository.save(event);
        return event;
    }

    public Event createEvent(CreateEventRequest request, UUID locationId) {
        var currentUser = authService.getCurrentUser();

        return createEvent(
                request,
                locationId,
                currentUser.getId()
        );
    }

    @Transactional
    public EventInformation createEventInformation(CreateEventInformationRequest request, Organizer organizer) {
        if (organizer == null) {
            throw new OrganizerNotFoundException();
        }
        var eventInformation = eventMapper.toEntity(request);
        eventInformation.setOrganizer(organizer);
        return eventInformation;
    }

    public record EventSectionRelatedSectionsMap(Map<Long, StandingSection> standingSectionsMap, Map<Long, SeatedSection> seatedSectionsMap) {
        public StandingSection getStandingSectionById(Long id) {
            return standingSectionsMap.get(id);
        }
        public SeatedSection getSeatedSectionById(Long id) {
            return seatedSectionsMap.get(id);
        }
    }
    private EventSectionRelatedSectionsMap getEventSectionRelatedSectionsMap(List<CreateEventSectionRequest> eventSectionRequests,
                                                                             Long locationSectionSubdivisionId) {
        var eventSectionRequestStandingSectionIds = eventSectionRequests.stream()
                .map(CreateEventSectionRequest::getStandingSectionId)
                .filter(Objects::nonNull)
                .toList();
        var eventSectionRequestSeatedSectionIds = eventSectionRequests.stream()
                .map(CreateEventSectionRequest::getSeatedSectionId)
                .filter(Objects::nonNull)
                .toList();
        var relatedStandingSections = standingSectionRepository.findAllByIdAndLocationSectionSubdivisionId(eventSectionRequestStandingSectionIds,
                locationSectionSubdivisionId);
        var relatedSeatedSections = seatedSectionRepository.findAllByIdAndLocationSectionSubdivisionId(eventSectionRequestSeatedSectionIds,
                locationSectionSubdivisionId);
        var relatedStandingSectionsIdMap = new HashMap<Long, StandingSection>();
        relatedStandingSections.forEach(section->relatedStandingSectionsIdMap.put(section.getId(), section));
        var relatedSeatedSectionsIdMap = new HashMap<Long, SeatedSection>();
        relatedSeatedSections.forEach(section->relatedSeatedSectionsIdMap.put(section.getId(), section));
        return new EventSectionRelatedSectionsMap(relatedStandingSectionsIdMap, relatedSeatedSectionsIdMap);
    }

    @Transactional
    public EventSection createEventSection(CreateEventSectionRequest request, Long locationSectionSubdivisionId,
                                           EventSectionRelatedSectionsMap eventSectionRelatedSectionsMap) {
        // This method requires a map of related standing and seated sections to avoid multiple database queries for
        // each event section request. If the map is not provided, it will be created within this method (this is the desired
        // behavior when creating just a single one event section). However, when creating multiple event sections, the
        // map should be created once and passed to this method.
        if (eventSectionRelatedSectionsMap == null) {
            eventSectionRelatedSectionsMap = getEventSectionRelatedSectionsMap(
                    List.of(request), locationSectionSubdivisionId
            );
        }

        var relatedStandingSection = eventSectionRelatedSectionsMap.getStandingSectionById(request.getStandingSectionId());
        var relatedSeatedSection = eventSectionRelatedSectionsMap.getSeatedSectionById(request.getSeatedSectionId());
        if (relatedStandingSection == null && relatedSeatedSection == null) {
            String relatedSectionName = null;

            if (request.getStandingSectionId() != null) {
                relatedSectionName = standingSectionRepository.findById(request.getStandingSectionId())
                        .map(section -> "Standing section with ID " + section.getId() + " and name " + section.getName())
                        .orElse(null);
            } else if (request.getSeatedSectionId() != null) {
                relatedSectionName = seatedSectionRepository.findById(request.getSeatedSectionId())
                        .map(section -> "Seated section with ID " + section.getId() + " and name " + section.getName())
                        .orElse(null);
            }

            if (relatedSectionName == null)
                throw new NoLocationSubdivisionSectionFoundOfAnyTypeException();
            throw new NoLocationSubdivisionSectionFoundOfAnyTypeException(relatedSectionName);
        }

        Integer maxTicketsNumber = null;
        if (request.getMaxTicketsNumber() == null) {
            if (relatedSeatedSection != null) {
                maxTicketsNumber = relatedSeatedSection.getTotalCapacity();
            } else
                maxTicketsNumber = relatedStandingSection.getMaxCapacity();
        }
        var eventSection = eventMapper.toEntity(request);
        eventSection.setMaxTicketsNumber(maxTicketsNumber);
        if (relatedSeatedSection != null) {
            eventSection.setSeatedSection(relatedSeatedSection);
        } else {
            eventSection.setStandingSection(relatedStandingSection);
        }
        return eventSection;
    }

    public PageableResponse<SearchResultsEventDto> getEvents(GetEventsRequest request, Pageable pageable) {
        Specification<Event> spec = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        // TODO: Do not show events that are not active (e.g. canceled, finished) to users that are not organizers of the event
//        spec = spec.and(EventSpec.hasEventStatus(request.getEventStatus()));
        spec = spec.and(EventSpec.hasStartDatetimeAfter(request.getStartDatetimeFrom()));
        spec = spec.and(EventSpec.hasStartDatetimeBefore(request.getStartDatetimeTo()));
        spec = spec.and(EventSpec.hasLocationNameLike(request.getLocationName()));
        spec = spec.and(EventSpec.hasLocationCityLike(request.getCity()));
        spec = spec.and(EventSpec.hasMinimumCapacity(request.getMinCapacity()));
        spec = spec.and(EventSpec.hasMinimumLeftTickets(request.getMinLeftTickets()));
        spec = spec.and(EventSpec.hasOrganizerLike(request.getOrganizer()));
        spec = spec.and(EventSpec.hasTitleLike(request.getTitle()));
        var locationPoint = request.getCoordinates() == null ? null :
                geometryService.createPoint(request.getCoordinates().getLongitude(), request.getCoordinates().getLatitude());
        spec = spec.and(EventSpec.isLocationWithinSpecificRadius(locationPoint, request.getRadiusInKm()));

        var res = eventRepository.findAll(spec, pageable);
        var mappedPage = res.map((event)-> {
            var eventMapped = eventMapper.toSearchResultsEventDto(event);
            if (locationPoint != null) {
                var userDist = geometryService.getDistanceBetweenTwoLocations(locationPoint.getY(), locationPoint.getX(),
                        event.getLocation().getLocation());
                eventMapped.getLocationData().setDistanceInKm(userDist);
            }
            return eventMapped;
        });
        return PageableHelper.toPageableResponse(mappedPage);
    }

    public long getEventAvailableTickets(Event eventWithSectionsData) {
        var reservedTicketsCount = ticketsRepository.countReservedTicketsByEventId(eventWithSectionsData.getId());
        return eventWithSectionsData.getAvailableTickets(reservedTicketsCount);
    }

    public EventDetailsDto getEventDetails(UUID eventId) {
        var event = eventRepository.findWithAllDetailsById(eventId)
                .orElseThrow(()->new EventNotFoundException(eventId));
        var eventMapped = eventMapper.toEventDetailsDto(event);
        eventMapped.setTicketsAvailable(getEventAvailableTickets(event));
        return eventMapped;
    }
}
