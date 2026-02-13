package com.eventtix.mappers.location;

import com.eventtix.dtos.location.CreateSeatRequest;
import com.eventtix.dtos.location.SeatDto;
import com.eventtix.entities.Seat;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SeatMapper {
    Seat toEntity(CreateSeatRequest request);
    SeatDto toDto(Seat seatEntity);
}
