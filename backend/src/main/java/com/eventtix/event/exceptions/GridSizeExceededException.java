package com.eventtix.event.exceptions;

import com.eventtix.locationSectionSubdivision.entities.GridCell;
import com.eventtix.locationSectionSubdivision.entities.GridDefinition;
import com.eventtix.locationSectionSubdivision.entities.LocationSectionSubdivision;
import org.jspecify.annotations.NonNull;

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
                    seatedSectionCellExceedsMaxSizeMsg(cell.x(), cell.y(), locationSectionSubdivision.getGridDefinition());
            case STANDING_SECTION_CELL_EXCEEDS_MAX_SIZE -> msg =
                    standingSectionCellExceedsMaxSizeMsg(cell.x(), cell.y(), locationSectionSubdivision.getGridDefinition());
            case SEAT_EXCEEDS_SECTION_MAX_SIZE -> msg =
                    String.format("A seat with coordinates (%d, %d) exceeds the maximum allowed grid size of the section: %s", seat.getCoordinateY(), seat.getCoordinateX(),
                            seatedSection != null ? seatedSection.getName() : null);
            case OVERLAPPING_SECTIONS -> msg =
                    overlappingSectionsMsg(cell.x(), cell.y());
            default -> msg = "Grid size exceeds the maximum allowed limit";
        }
        super(msg);
    }

    public static String standingSectionCellExceedsMaxSizeMsg(int cellX, int cellY, GridDefinition gridDefinition) {
        return String.format("A cell (%d, %d) in the standing section exceeds the maximum allowed grid size: %s", cellY, cellX, gridDefinition);
    }

    public static String seatedSectionCellExceedsMaxSizeMsg(int cellX, int cellY, GridDefinition gridDefinition) {
        return String.format("A cell (%d, %d) in the seated section exceeds the maximum allowed grid size: %s", cellY, cellX, gridDefinition);
    }

    public static String overlappingSectionsMsg(int cellX, int cellY) {
        return String.format("A cell (%d, %d) is occupied by more than one section", cellY, cellX);
    }
}
