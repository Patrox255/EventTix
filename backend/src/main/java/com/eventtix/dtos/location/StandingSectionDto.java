package com.eventtix.dtos.location;

import com.eventtix.entities.GridCell;
import lombok.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class StandingSectionDto implements Serializable {
    private String name;
    private Integer maxCapacity;
    private Boolean active = true;
    private List<GridCell> gridCells = new ArrayList<>();
}