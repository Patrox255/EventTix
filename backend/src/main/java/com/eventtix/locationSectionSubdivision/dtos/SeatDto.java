package com.eventtix.locationSectionSubdivision.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;

@AllArgsConstructor
@Getter
@ToString
public class SeatDto implements Serializable {
    private final Long id;
    private final String seatNumber;
    private final Integer coordinateX;
    private final Integer coordinateY;
}