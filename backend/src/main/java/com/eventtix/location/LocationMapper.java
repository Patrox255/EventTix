package com.eventtix.location;

import com.eventtix.location.dtos.CreateLocationRequest;
import com.eventtix.location.dtos.LocationDto;
import com.eventtix.location.dtos.SearchResultsLocationDto;
import com.eventtix.event.entities.Event;
import com.eventtix.location.entities.Location;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface LocationMapper {
    Location toEntity(CreateLocationRequest request);

    @Mapping(target = "latitude", expression = "java(locationEntity.getLocation().getY())")
    @Mapping(target = "longitude", expression = "java(locationEntity.getLocation().getX())")
    LocationDto toDto(Location locationEntity);
    public default UUID toUuid(Event event) {
        return event.getId();
    }

    @Mapping(target = "latitude", expression = "java(locationEntity.getLocation().getY())")
    @Mapping(target = "longitude", expression = "java(locationEntity.getLocation().getX())")

    SearchResultsLocationDto toSearchResultsDto(Location locationEntity);
}
