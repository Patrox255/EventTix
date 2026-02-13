package com.eventtix.dtos.location;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class CreateLocationSectionSubdivisionRequest {
//    @org.hibernate.validator.constraints.UUID(message = "Location ID must be a valid UUID")
    @NotNull(message = "Location ID is required")
    private UUID locationId;

    @NotBlank(message = "Name is required")
    private String name;

    @Valid
    private GridDefinitionDto gridDefinition;

    @Valid
    private List<@Valid CreateStandingSectionRequest> standingSectionRequests = new ArrayList<>();

    @Valid
    private List<@Valid CreateSeatedSectionRequest> seatedSectionRequests = new ArrayList<>();
}
