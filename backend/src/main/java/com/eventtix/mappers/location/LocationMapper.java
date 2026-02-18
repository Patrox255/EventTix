package com.eventtix.mappers.location;

import com.eventtix.dtos.location.CreateLocationRequest;
import com.eventtix.dtos.location.LocationDto;
import com.eventtix.dtos.location.SearchResultsLocationDto;
import com.eventtix.entities.Event;
import com.eventtix.entities.Location;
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
