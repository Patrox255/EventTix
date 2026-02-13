package com.eventtix.mappers.location;

import com.eventtix.dtos.location.CreateStandingSectionRequest;
import com.eventtix.dtos.location.StandingSectionDto;
import com.eventtix.entities.StandingSection;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StandingSectionMapper {
    StandingSection toEntity(CreateStandingSectionRequest request);
    StandingSectionDto toDto(StandingSection standingSectionEntity);
}
