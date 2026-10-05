package com.eventtix.event;

import com.eventtix.event.dtos.CreateEventInformationRequest;
import com.eventtix.event.dtos.CreateEventRequest;
import com.eventtix.event.dtos.CreateEventSectionRequest;
import com.eventtix.event.dtos.SearchResultsEventDto;
import com.eventtix.event.entities.Event;
import com.eventtix.event.entities.EventInformation;
import com.eventtix.event.entities.EventSection;
import com.eventtix.location.dtos.SearchResultsEventLocationDto;
import com.eventtix.location.entities.Location;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventMapper {
    Event toEntity(CreateEventRequest request);
    EventInformation toEntity(CreateEventInformationRequest request);
    EventSection toEntity(CreateEventSectionRequest request);
    @Mapping(source="location", target="locationData")
    @Mapping(target="subdivisionMaxCapacity", expression = "java(event.getLocationSectionSubdivision().getMaxCapacity())")
    @Mapping(target="title", expression = "java(event.getEventInformation().getTitle())")
    @Mapping(target="organizer", expression = "java(event.getEventInformation().getOrganizer().getName())")
    SearchResultsEventDto toSearchResultsEventDto(Event event);
    @Mapping(target = "latitude", expression = "java(location.getLocation().getY())")
    @Mapping(target = "longitude", expression = "java(location.getLocation().getX())")

    SearchResultsEventLocationDto toSearchResultsEventLocationDto(Location location);
}
