package com.eventtix.locationSectionSubdivision.dtos;

import com.eventtix.locationSectionSubdivision.HexColor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class CreateSeatedSectionRequest implements Serializable {
    @NotBlank(message = "Name is required")
    String name;

    @HexColor
    String color;

    @Valid
    @NotEmpty(message = "At least one grid cell is required")
    private List<@Valid GridCellDto> gridCells;

    @Valid
    @NotNull(message = "Grid definition of the seated section is required")
    private GridDefinitionDto gridDefinition;

    @Positive(message = "Location section subdivision ID must be a positive number")
    private Long locationSectionSubdivisionId;

    @Valid
    @NotEmpty(message = "At least one seat is required")
    private List<@Valid CreateSeatRequest> seatRequests = new ArrayList<>();
}