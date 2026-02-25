package com.eventtix.dtos.location;

import com.eventtix.entities.GridCell;
import com.eventtix.entities.GridDefinition;
import lombok.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class SeatedSectionWithSeatsDto implements Serializable {
    private Long id;
    private String name;
    private String color;
    private Boolean active = true;
    private GridDefinition gridDefinition;
    private List<GridCell> gridCells = new ArrayList<>();
    private List<SeatDto> seats = new ArrayList<>();
}