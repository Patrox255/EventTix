package com.eventtix.locationSectionSubdivision.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GridDefinitionDto {
    @NotNull(message = "Width of the grid is required")
    @Positive(message = "Width of the grid must be a positive integer")
    private int x;
    @NotNull(message = "Height of the grid is required")
    @Positive(message = "Height of the grid must be a positive integer")
    private int y;
}
