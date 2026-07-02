package com.eventtix.locationSectionSubdivision.dtos;

import com.eventtix.locationSectionSubdivision.entities.GridCell;
import com.eventtix.locationSectionSubdivision.entities.GridDefinition;
import lombok.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class SeatedSectionDto implements Serializable {
    private Long id;
    private String name;
    private String color;
    private Boolean active = true;
    private GridDefinition gridDefinition;
    private long seatsNumber;
    private List<GridCell> gridCells = new ArrayList<>();
}