package com.eventtix.locationSectionSubdivision.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class CreateLocationSectionSubdivisionRequest {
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
