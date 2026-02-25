package com.eventtix.mappers.location;

import com.eventtix.dtos.location.CreateSeatRequest;
import com.eventtix.dtos.location.CreateSeatedSectionRequest;
import com.eventtix.dtos.location.SeatedSectionDto;
import com.eventtix.dtos.location.SeatedSectionWithSeatsDto;
import com.eventtix.entities.Seat;
import com.eventtix.entities.SeatedSection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SeatedSectionMapper {
    SeatedSection toEntity(CreateSeatedSectionRequest request);
    @Mapping(target="seatsNumber", expression = "java((long)seatedSectionEntity.getSeats().size())")
    SeatedSectionDto toDto(SeatedSection seatedSectionEntity);
    SeatedSectionWithSeatsDto toDtoWithSeatsData(SeatedSection seatedSectionEntity);
}
