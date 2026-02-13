package com.eventtix.dtos.location;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class GridCellDto {
    @NotNull(message = "X coordinate of the grid cell is required")
    @PositiveOrZero(message = "X coordinate of the grid cell must be a non-negative integer")
    private Integer x;
    @NotNull(message = "Y coordinate of the grid cell is required")
    @PositiveOrZero(message = "Y coordinate of the grid cell must be a non-negative integer")
    private Integer y;
}
