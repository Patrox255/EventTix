package com.eventtix.event.dtos;

import com.eventtix.generic.validators.FieldOrder;
import com.eventtix.location.dtos.CoordinatesDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.Instant;

@Data
@FieldOrder(
        firstField = "startDatetimeFrom",
        secondField = "startDatetimeTo",
        message = "Desired events start date must be before the desired end date"
)
public class GetEventsRequest {
    private String title;
    private String city;
    private String locationName;
    private String organizer;
    private Instant startDatetimeFrom;
    private Instant startDatetimeTo;
    @Min(value=1, message = "Minimum capacity must be at least 1")
    private Integer minCapacity;
    @Min(value=0, message = "Minimum left tickets must be at least 0")
    private Integer minLeftTickets;
    @Valid
    private CoordinatesDto coordinates;
    @PositiveOrZero(message = "Radius in km must be zero or positive")
    private Double radiusInKm;
}
