package com.eventtix.event;

import com.eventtix.event.dtos.*;
import com.eventtix.event.entities.Event;
import com.eventtix.event.entities.EventInformation;
import com.eventtix.event.entities.EventSection;
import com.eventtix.event.entities.Organizer;
import com.eventtix.location.dtos.SearchResultsEventLocationDto;
import com.eventtix.location.entities.Location;
import com.eventtix.locationSectionSubdivision.mappers.SeatedSectionMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                // Had to use it in order to include maxSeatsNumber in the EventSectionDetailsDto seated section field,
                // otherwise it wouldn't get calculated and would be 0
                SeatedSectionMapper.class
        }
)
public interface EventMapper {
    Event toEntity(CreateEventRequest request);
    EventInformation toEntity(CreateEventInformationRequest request);
    EventSection toEntity(CreateEventSectionRequest request);
    @Mapping(source="location", target="locationData")
    @Mapping(target="title", expression = "java(event.getEventInformation().getTitle())")
    @Mapping(target="organizer", expression = "java(event.getEventInformation().getOrganizer().getName())")
    @Mapping(target="eventStatus", expression = "java(event.getEventStatus().getName())")
    SearchResultsEventDto toSearchResultsEventDto(Event event);
    @Mapping(target = "latitude", expression = "java(location.getLocation().getY())")
    @Mapping(target = "longitude", expression = "java(location.getLocation().getX())")

    SearchResultsEventLocationDto toSearchResultsEventLocationDto(Location location);
    @Mapping(target = "summary", expression = "java(event.getEventInformation().getSummary())")
    @Mapping(target = "detailedDescription", expression = "java(event.getEventInformation().getDetailedDescription())")
    @Mapping(target = "title", expression = "java(event.getEventInformation().getTitle())")
    @Mapping(target = "eventStatus", expression = "java(event.getEventStatus().getName())")
    @Mapping(target = "organizer", expression = "java(toOrganizerDto(event.getEventInformation().getOrganizer()))")
    EventDetailsDto toEventDetailsDto(Event event);
    OrganizerDto toOrganizerDto(Organizer organizer);
    @Mapping(target = "effectivePrice", expression = "java(eventSection.getEffectivePrice().amount())")
    EventSectionDetailsDto toEventSectionDetailsDto(EventSection eventSection);

    @Mapping(target = "eventStatus", expression = "java(event.getEventStatus().getName())")
    @Mapping(target="locationData", source = "location")
    @Mapping(target = "title", expression = "java(event.getEventInformation().getTitle())")
    @Mapping(target = "organizer", expression = "java(event.getEventInformation().getOrganizer().getName())")
    CheckoutTicketEventDetailsDto toCheckoutTicketEventDetailsDto(Event event);
}
