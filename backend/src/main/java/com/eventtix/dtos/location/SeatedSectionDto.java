package com.eventtix.dtos.location;

import com.eventtix.entities.GridCell;
import com.eventtix.entities.GridDefinition;
import lombok.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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
    private Long seatsNumber;
    private List<GridCell> gridCells = new ArrayList<>();
}