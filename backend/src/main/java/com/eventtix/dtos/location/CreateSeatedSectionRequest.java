package com.eventtix.dtos.location;

import com.eventtix.validators.HexColor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Value;
import org.hibernate.validator.constraints.Length;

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

    private Long locationSectionSubdivisionId;

    @Valid
    @NotEmpty(message = "At least one seat is required")
    private List<@Valid CreateSeatRequest> seatRequests = new ArrayList<>();
}