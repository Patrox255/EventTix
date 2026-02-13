package com.eventtix.mappers.location;

import com.eventtix.dtos.location.CreateLocationSectionSubdivisionRequest;
import com.eventtix.dtos.location.CreateSeatedSectionRequest;
import com.eventtix.dtos.location.GridDefinitionDto;
import com.eventtix.dtos.location.LocationSectionSubdivisionDto;
import com.eventtix.entities.GridDefinition;
import com.eventtix.entities.LocationSectionSubdivision;
import com.eventtix.entities.SeatedSection;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LocationSectionSubdivisionMapper {
    LocationSectionSubdivision toEntity(CreateLocationSectionSubdivisionRequest request);
    LocationSectionSubdivisionDto toDto(LocationSectionSubdivision locationSectionSubdivision);
}
