package com.eventtix.mappers.location;

import com.eventtix.dtos.location.*;
import com.eventtix.entities.GridDefinition;
import com.eventtix.entities.LocationSectionSubdivision;
import com.eventtix.entities.SeatedSection;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LocationSectionSubdivisionMapper {
    LocationSectionSubdivision toEntity(CreateLocationSectionSubdivisionRequest request);
    LocationSectionSubdivisionDto toDto(LocationSectionSubdivision locationSectionSubdivision);
}
