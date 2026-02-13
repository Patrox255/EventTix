package com.eventtix.mappers.location;

import com.eventtix.dtos.location.CreateSeatRequest;
import com.eventtix.dtos.location.CreateSeatedSectionRequest;
import com.eventtix.dtos.location.SeatedSectionDto;
import com.eventtix.entities.Seat;
import com.eventtix.entities.SeatedSection;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SeatedSectionMapper {
    SeatedSection toEntity(CreateSeatedSectionRequest request);
    SeatedSectionDto toDto(SeatedSection seatedSectionEntity);
}
