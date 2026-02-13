package com.eventtix.dtos.location;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class GridDefinitionDto {
    @NotNull(message = "Width of the grid is required")
    @Positive(message = "Width of the grid must be a positive integer")
    private int x;
    @NotNull(message = "Height of the grid is required")
    @Positive(message = "Height of the grid must be a positive integer")
    private int y;
}
