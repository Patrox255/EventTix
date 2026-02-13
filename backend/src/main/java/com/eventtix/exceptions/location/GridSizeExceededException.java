package com.eventtix.exceptions.location;

import com.eventtix.entities.GridCell;
import com.eventtix.entities.LocationSectionSubdivision;
import com.eventtix.entities.Seat;

public class GridSizeExceededException extends RuntimeException {
    public GridSizeExceededException(String message) {
        super(message);
    }
    public GridSizeExceededException() {
        super("Grid size exceeds the maximum allowed limit");
    }
    public GridSizeExceededException(
            GridSizeExceededExceptionConstructorData data) {
        String msg = null;
        var cell = data.getCell();
        var locationSectionSubdivision = data.getLocationSectionSubdivision();
        var seat = data.getSeat();
        var seatedSection = data.getSeatedSection();
        switch(data.getTypes()) {
            case SEATED_SECTION_CELL_EXCEEDS_MAX_SIZE -> msg =
                    String.format("A cell (%d, %d) in the seated section exceeds the maximum allowed grid size: %s", cell.y(), cell.x(), locationSectionSubdivision.getGridDefinition());
            case STANDING_SECTION_CELL_EXCEEDS_MAX_SIZE -> msg =
                    String.format("A cell (%d, %d) in the standing section exceeds the maximum allowed grid size: %s", cell.y(), cell.x(), locationSectionSubdivision.getGridDefinition());
            case SEAT_EXCEEDS_SECTION_MAX_SIZE -> msg =
                    String.format("A seat with coordinates (%d, %d) exceeds the maximum allowed grid size of the section: %s", seat.getCoordinateY(), seat.getCoordinateX(),
                            seatedSection != null ? seatedSection.getName() : null);
            case OVERLAPPING_SECTIONS -> msg =
                    String.format("A cell (%d, %d) is occupied by more than one section", cell.y(), cell.x());
            default -> msg = "Grid size exceeds the maximum allowed limit";
        }
        super(msg);
    }
}
