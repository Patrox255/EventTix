package com.eventtix.locationSectionSubdivision.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GridCellDto {
    @NotNull(message = "X coordinate of the grid cell is required")
//    @PositiveOrZero(message = "X coordinate of the grid cell must be a non-negative integer")
    @Min(value = 1, message = "X coordinate of the grid cell must be a positive integer")
    private Integer x;
    @NotNull(message = "Y coordinate of the grid cell is required")
    @PositiveOrZero(message = "Y coordinate of the grid cell must be a non-negative integer")
    private Integer y;
}
