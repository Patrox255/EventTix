package com.eventtix.exceptions.location;

import com.eventtix.entities.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class GridSizeExceededExceptionConstructorData {
    private GridSizeExceededExceptionTypes types;
    private GridCell cell;
    private LocationSectionSubdivision locationSectionSubdivision;
    private Seat seat;
    private SeatedSection seatedSection;
    private StandingSection standingSection;
}
