package com.eventtix.event;

import com.eventtix.event.dtos.*;
import com.eventtix.event.entities.*;
import com.eventtix.event.exceptions.*;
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
import com.eventtix.ticket.TicketRepository;
import com.eventtix.ticket.entities.TicketStatusEnum;
import com.eventtix.user.auth.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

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
    private final TicketRepository ticketRepository;
    private final EventStatusRepository eventStatusRepository;

    @Transactional
    public Event createEvent(CreateEventRequest request, UUID providedLocationId, Integer userId) {
        var relatedLocation = locationRepository.findById(providedLocationId)
                .orElseThrow(() -> new LocationNotFoundException(providedLocationId));
        var relatedLocationSubdivision = locationSectionSubdivisionRepository.getLocationSectionSubdivisionById(request.getLocationSectionSubdivisionId())
                .orElseThrow(() -> new LocationSectionSubdivisionNotFoundException(request.getLocationSectionSubdivisionId()));
        var relatedOrganizer = organizerRepository.findById(request.getOrganizerId())
                .orElseThrow(() -> new OrganizerNotFoundException(request.getOrganizerId()));
        if (!organizerRepository.isUserIdOneOfTheOrganizerMembers(relatedOrganizer.getId(), userId)) {
            throw new UserDoesNotBelongToAnOrganizerException(true, relatedOrganizer.getId(), userId);
        }
        var event = eventMapper.toEntity(request);
        if (request.getEventStatusEnum() != null) {
            var eventStatusEntity = getEventStatusEntity(request.getEventStatusEnum());
            event.setEventStatus(eventStatusEntity);
        }
        event.setLocation(relatedLocation);
        event.setLocationSectionSubdivision(relatedLocationSubdivision);
        var eventInformation = createEventInformation(request.getEventInformation(), relatedOrganizer);
        event.setEventInformation(eventInformation);

        var eventStandingSectionIds = request.getEventSectionRequests().stream()
                .map(CreateEventSectionRequest::getStandingSectionId)
                .filter(Objects::nonNull)
                .toList();
        var eventSeatedSectionIds = request.getEventSectionRequests().stream()
                .map(CreateEventSectionRequest::getSeatedSectionId)
                .filter(Objects::nonNull)
                .toList();
        var eventSectionRelatedSectionsMap = getEventSectionRelatedSectionsMap(eventStandingSectionIds, eventSeatedSectionIds,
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

    public record EventSectionRelatedSectionsMap(Map<Long, StandingSection> standingSectionsMap,
                                                 Map<Long, SeatedSection> seatedSectionsMap) {
        public StandingSection getStandingSectionById(Long id) {
            return standingSectionsMap.get(id);
        }

        public SeatedSection getSeatedSectionById(Long id) {
            return seatedSectionsMap.get(id);
        }
    }

    public EventSectionRelatedSectionsMap getEventSectionRelatedSectionsMap(List<Long> eventStandingSectionIds, List<Long> eventSeatedSectionIds,
                                                                            Long locationSectionSubdivisionId) {
        var eventSectionRequestStandingSectionIds = eventStandingSectionIds.stream()
                .filter(Objects::nonNull)
                .toList();
        var eventSectionRequestSeatedSectionIds = eventSeatedSectionIds.stream()
                .filter(Objects::nonNull)
                .toList();
        var relatedStandingSections = standingSectionRepository.findAllByIdAndLocationSectionSubdivisionId(eventSectionRequestStandingSectionIds,
                locationSectionSubdivisionId);
        var relatedSeatedSections = seatedSectionRepository.findAllByIdAndLocationSectionSubdivisionId(eventSectionRequestSeatedSectionIds,
                locationSectionSubdivisionId);
        var relatedStandingSectionsIdMap = new HashMap<Long, StandingSection>();
        relatedStandingSections.forEach(section -> relatedStandingSectionsIdMap.put(section.getId(), section));
        var relatedSeatedSectionsIdMap = new HashMap<Long, SeatedSection>();
        relatedSeatedSections.forEach(section -> relatedSeatedSectionsIdMap.put(section.getId(), section));
        return new EventSectionRelatedSectionsMap(relatedStandingSectionsIdMap, relatedSeatedSectionsIdMap);
    }

    // Only use this method when the event has been fetched with its eventSections, and for each eventSection
    // its seatedSection and standingSection.
    public EventSectionRelatedSectionsMap getEventSectionRelatedSectionsMap(Event event) {
        var eventSectionsDistribution = event.getEventSectionsTypesDistributionInfoForEventWithSectionsData();
        return getEventSectionRelatedSectionsMap(eventSectionsDistribution, event.getLocationSectionSubdivision().getId());
    }

    public EventSectionRelatedSectionsMap getEventSectionRelatedSectionsMap(Event.EventSectionsTypesDistributionInfo eventSectionsTypesDistributionInfo,
                                                                            Long locationSectionSubdivisionId) {
        return getEventSectionRelatedSectionsMap(eventSectionsTypesDistributionInfo.eventStandingSectionIds(),
                eventSectionsTypesDistributionInfo.eventSeatedSectionIds(), locationSectionSubdivisionId);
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
                    List.of(request.getStandingSectionId()), List.of(request.getSeatedSectionId()), locationSectionSubdivisionId
            );
        }

        StandingSection relatedStandingSection = null;
        SeatedSection relatedSeatedSection = null;
        if (request.getStandingSectionId() != null) {
            var res = validateWhetherStandingSectionBelongsToEventSection(
                    eventSectionRelatedSectionsMap,
                    request.getStandingSectionId(),
                    true
            );
            if (res.isValid()) {
                relatedStandingSection = res.standingSection();
            }
        } else if (request.getSeatedSectionId() != null) {
            var res = validateWhetherSeatedSectionBelongsToEventSection(
                    eventSectionRelatedSectionsMap,
                    request.getSeatedSectionId(),
                    true
            );
            if (res.isValid()) {
                relatedSeatedSection = res.seatedSection();
            }
        } else {
            throw new NoLocationSubdivisionSectionFoundOfAnyTypeException();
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

    record EventSectionSeatedSectionValidationResult(boolean isValid, SeatedSection seatedSection) {
    }

    record EventSectionStandingSectionValidationResult(boolean isValid, StandingSection standingSection) {
    }

    public EventSectionStandingSectionValidationResult validateWhetherStandingSectionBelongsToEventSection(
            EventSectionRelatedSectionsMap sectionsMap,
            long standingSectionId,
            boolean throwExceptionIfNotFound
    ) {
        var relatedStandingSection = sectionsMap.getStandingSectionById(standingSectionId);
        if (relatedStandingSection == null) {
            var relatedSectionName = standingSectionRepository.findById(standingSectionId)
                    .map(section -> "Standing section with ID " + section.getId() + " and name " + section.getName())
                    .orElse(null);

            if (throwExceptionIfNotFound) {
                if (relatedSectionName == null)
                    throw new NoLocationSubdivisionSectionFoundOfAnyTypeException();
                throw new NoLocationSubdivisionSectionFoundOfAnyTypeException(relatedSectionName);
            }
            return new EventSectionStandingSectionValidationResult(false, null);
        }
        return new EventSectionStandingSectionValidationResult(true, relatedStandingSection);
    }

    public EventSectionSeatedSectionValidationResult validateWhetherSeatedSectionBelongsToEventSection(
            EventSectionRelatedSectionsMap sectionsMap,
            long seatedSectionId,
            boolean throwExceptionIfNotFound
    ) {
        var relatedSeatedSection = sectionsMap.getSeatedSectionById(seatedSectionId);
        if (relatedSeatedSection == null) {
            var relatedSectionName = seatedSectionRepository.findById(seatedSectionId)
                    .map(section -> "Seated section with ID " + section.getId() + " and name " + section.getName())
                    .orElse(null);

            if (throwExceptionIfNotFound) {
                if (relatedSectionName == null)
                    throw new NoLocationSubdivisionSectionFoundOfAnyTypeException();
                throw new NoLocationSubdivisionSectionFoundOfAnyTypeException(relatedSectionName);
            }
            return new EventSectionSeatedSectionValidationResult(false, null);
        }
        return new EventSectionSeatedSectionValidationResult(true, relatedSeatedSection);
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
        var mappedPage = res.map((event) -> {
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
        var reservedTicketsCount = ticketRepository.countReservedTicketsByEventId(
                eventWithSectionsData.getId(),
                TicketStatusEnum.PAID,
                TicketStatusEnum.NOT_PAID,
                Instant.now()
        );
        return eventWithSectionsData.getAvailableTickets(reservedTicketsCount);
    }

    public record EventStandingSectionCurrentTicketsStats(long availableTicketsCount, long paidTicketsCount,
                                                          long reservedTicketsCount) {
    }

    public EventStandingSectionCurrentTicketsStats getEventStandingSectionCurrentTicketsStats(
            Event eventWithSectionsData, long standingSectionId) {
        var stats = ticketRepository.getEventStandingSectionReservedTicketsStats(
                eventWithSectionsData.getId(),
                standingSectionId,
                TicketStatusEnum.PAID,
                TicketStatusEnum.NOT_PAID,
                Instant.now()
        );
        var availableTicketsCount = eventWithSectionsData.getEventStandingSectionAvailableTicketsCount(
                stats.reservedNotPaidTicketsCount() + stats.paidTicketsCount(), standingSectionId);
        return new EventStandingSectionCurrentTicketsStats(
                availableTicketsCount,
                stats.paidTicketsCount(),
                stats.reservedNotPaidTicketsCount()
        );
    }

    public EventDetailsDto getEventDetails(UUID eventId) {
        var event = eventRepository.findWithAllDetailsById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));
        var eventMapped = eventMapper.toEventDetailsDto(event);
        eventMapped.setTicketsAvailable(getEventAvailableTickets(event));
        return eventMapped;
    }

    public EventStatus getEventStatusEntity(EventStatusEnum eventStatusEnum) {
        return eventStatusRepository.findByName(eventStatusEnum)
                .orElseThrow(() -> new EventStatusNotFoundException(eventStatusEnum));
    }

    public void checkEventStatusForNewTicket(UUID eventId) {
        checkEventStatusesForNewTickets(List.of(eventId));
    }

    // This method is utilized in cases where multiple events are being checked for their statuses, such as when trying
    // to create tickets for multiple events at once (checkout), therefore n+1 problem is avoided.
    public void checkEventStatusesForNewTickets(List<UUID> eventIds) {
        var invalidEventStatusTitlesList = eventRepository.getTitlesOfEventsNotAllowingForNewTicketsByEventIds(
                eventIds, EventStatusEnum.ACTIVE);
        if (!invalidEventStatusTitlesList.isEmpty()) {
            throw new EventStatusDoesNotAllowForNewTicketsException(invalidEventStatusTitlesList.getFirst());
        }
    }
}
