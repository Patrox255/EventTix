package com.eventtix.dtos.location;

import com.eventtix.entities.GridCell;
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
    private String name;
    private Boolean active = true;
    private List<GridCell> gridCells = new ArrayList<>();
    private Set<SeatDto> seats = new LinkedHashSet<>();
}