package com.eventtix.location.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class GetLocationsRequest {
    private String city;

    @Valid
    private CoordinatesDto coordinates;
    @PositiveOrZero(message = "Radius in km must be zero or positive")
    private Double radiusInKm;

    @Min(value = 1, message = "Minimum capacity must be at least 1")
    private Integer minCapacity;
}
