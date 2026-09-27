package com.eventtix.locationSectionSubdivision.dtos;

import com.eventtix.locationSectionSubdivision.HexColor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class CreateStandingSectionRequest implements Serializable {
    @NotBlank(message = "Name is required")
    String name;
    @HexColor
    String color;
    @NotNull(message = "Maximum number of tickets is required")
    @Positive(message = "Maximum number of tickets must be a positive integer")
    Integer maxCapacity;
    @Valid
    @NotEmpty(message = "At least one grid cell is required")
    private List<@Valid GridCellDto> gridCells = new ArrayList<>();

    @Positive(message = "Location Section Subdivision ID must be a positive integer")
    private Long locationSectionSubdivisionId;
}