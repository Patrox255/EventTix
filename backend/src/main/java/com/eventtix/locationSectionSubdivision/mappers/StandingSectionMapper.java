package com.eventtix.locationSectionSubdivision.mappers;

import com.eventtix.locationSectionSubdivision.dtos.CreateStandingSectionRequest;
import com.eventtix.locationSectionSubdivision.dtos.StandingSectionDto;
import com.eventtix.locationSectionSubdivision.entities.StandingSection;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StandingSectionMapper {
    StandingSection toEntity(CreateStandingSectionRequest request);
    StandingSectionDto toDto(StandingSection standingSectionEntity);
}
