package com.eventtix.locationSectionSubdivision.mappers;

import com.eventtix.locationSectionSubdivision.dtos.CreateSeatRequest;
import com.eventtix.locationSectionSubdivision.dtos.SeatDto;
import com.eventtix.locationSectionSubdivision.entities.Seat;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SeatMapper {
    Seat toEntity(CreateSeatRequest request);
    SeatDto toDto(Seat seatEntity);
}
