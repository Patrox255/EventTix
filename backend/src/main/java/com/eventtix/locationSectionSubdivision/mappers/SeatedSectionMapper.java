package com.eventtix.locationSectionSubdivision.mappers;

import com.eventtix.locationSectionSubdivision.dtos.CreateSeatedSectionRequest;
import com.eventtix.locationSectionSubdivision.dtos.SeatedSectionDto;
import com.eventtix.locationSectionSubdivision.dtos.SeatedSectionWithSeatsDto;
import com.eventtix.locationSectionSubdivision.entities.SeatedSection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SeatedSectionMapper {
    SeatedSection toEntity(CreateSeatedSectionRequest request);
    @Mapping(target="seatsNumber", expression = "java((long)seatedSectionEntity.getSeats().size())")
    SeatedSectionDto toDto(SeatedSection seatedSectionEntity);
    SeatedSectionWithSeatsDto toDtoWithSeatsData(SeatedSection seatedSectionEntity);
}
