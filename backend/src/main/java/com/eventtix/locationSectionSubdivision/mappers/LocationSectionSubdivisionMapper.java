package com.eventtix.locationSectionSubdivision.mappers;

import com.eventtix.locationSectionSubdivision.dtos.CreateLocationSectionSubdivisionRequest;
import com.eventtix.locationSectionSubdivision.dtos.LocationSectionSubdivisionDto;
import com.eventtix.locationSectionSubdivision.dtos.LocationSectionSubdivisionGeneralInfoDto;
import com.eventtix.locationSectionSubdivision.entities.LocationSectionSubdivision;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LocationSectionSubdivisionMapper {
    LocationSectionSubdivision toEntity(CreateLocationSectionSubdivisionRequest request);
    LocationSectionSubdivisionDto toDto(LocationSectionSubdivision locationSectionSubdivision);
    LocationSectionSubdivisionGeneralInfoDto toGeneralInfoDto(LocationSectionSubdivision locationSectionSubdivision);
}
