package com.eventtix.locationSectionSubdivision.dtos;

import com.eventtix.locationSectionSubdivision.SeatNumber;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class CreateSeatRequest {
    private Long seatedSectionId;

    @NotNull(message = "Cell X coordinate is required")
    @PositiveOrZero(message = "Cell X coordinate must be a non-negative integer")
    private Integer coordinateX;
    @NotNull(message = "Cell Y coordinate is required")
    @PositiveOrZero(message = "Cell Y coordinate must be a non-negative integer")
    private  Integer coordinateY;
    // Not necessary as otherwise seat number is auto-generated but in case someone wants to come up with a specific seat number, they can do so by providing it in the request
    @SeatNumber
    private String seatNumber;
}
