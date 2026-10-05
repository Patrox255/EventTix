package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import com.eventtix.locationSectionSubdivision.entities.GridDefinition;
import org.springframework.http.HttpStatus;

public class GridSizeExceededException extends FriendlyException {
    public GridSizeExceededException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
    public GridSizeExceededException() {
        super("Grid size exceeds the maximum allowed limit", HttpStatus.BAD_REQUEST);
    }
    public GridSizeExceededException(
            GridSizeExceededExceptionConstructorData data) {
        super(messageFor(data), HttpStatus.BAD_REQUEST);
    }

    private static String messageFor(GridSizeExceededExceptionConstructorData data) {
        var cell = data.getCell();
        var locationSectionSubdivision = data.getLocationSectionSubdivision();
        var seat = data.getSeat();
        var seatedSection = data.getSeatedSection();
        return switch (data.getTypes()) {
            case SEATED_SECTION_CELL_EXCEEDS_MAX_SIZE ->
                    seatedSectionCellExceedsMaxSizeMsg(cell.x(), cell.y(), locationSectionSubdivision.getGridDefinition());
            case STANDING_SECTION_CELL_EXCEEDS_MAX_SIZE ->
                    standingSectionCellExceedsMaxSizeMsg(cell.x(), cell.y(), locationSectionSubdivision.getGridDefinition());
            case SEAT_EXCEEDS_SECTION_MAX_SIZE ->
                    String.format("A seat with coordinates (%d, %d) exceeds the maximum allowed grid size of the section: %s",
                            seat.getCoordinateY(), seat.getCoordinateX(), seatedSection != null ? seatedSection.getName() : null);
            case OVERLAPPING_SECTIONS -> overlappingSectionsMsg(cell.x(), cell.y());
        };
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
