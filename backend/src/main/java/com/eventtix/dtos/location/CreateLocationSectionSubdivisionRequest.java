package com.eventtix.dtos.location;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateLocationSectionSubdivisionRequest {
    @org.hibernate.validator.constraints.UUID(message = "Location ID must be a valid UUID")
    @NotNull(message = "Location ID is required")
    private UUID locationId;

    @NotBlank(message = "Name is required")
    private String name;


}
