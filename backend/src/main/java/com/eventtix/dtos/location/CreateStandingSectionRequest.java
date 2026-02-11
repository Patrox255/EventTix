package com.eventtix.dtos.location;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.Value;

import java.io.Serializable;

@Data
public class CreateStandingSectionRequest implements Serializable {
    @NotBlank(message = "Name is required")
    String name;
    @NotNull(message = "Maximum number of tickets is required")
    @Positive(message = "Maximum number of tickets must be a positive integer")
    Integer maxCapacity;
}