package com.eventtix.dtos.location;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.Value;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class CreateSeatedSectionRequest implements Serializable {
    @NotBlank(message = "Name is required")
    String name;

    @Valid
    @NotEmpty(message = "At least one grid cell is required")
    private List<@Valid GridCellDto> gridCells;

    private Long locationSectionSubdivisionId;

    @Valid
    @NotEmpty(message = "At least one seat is required")
    private List<@Valid CreateSeatRequest> seatRequests = new ArrayList<>();
}