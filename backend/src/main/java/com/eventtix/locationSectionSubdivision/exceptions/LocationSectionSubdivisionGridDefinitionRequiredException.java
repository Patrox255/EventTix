package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class LocationSectionSubdivisionGridDefinitionRequiredException extends FriendlyException {
    public LocationSectionSubdivisionGridDefinitionRequiredException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
    public LocationSectionSubdivisionGridDefinitionRequiredException() {
        super("Grid definition is required for location section subdivisions", HttpStatus.BAD_REQUEST);
    }
    public LocationSectionSubdivisionGridDefinitionRequiredException(LocationSectionSubdivisionGridDefinitionRequiredExceptionTypes type) {
        super(messageFor(type), HttpStatus.BAD_REQUEST);
    }

    private static String messageFor(LocationSectionSubdivisionGridDefinitionRequiredExceptionTypes type) {
        return switch (type) {
            case SEATED_SECTION_CREATION -> "Grid definition is required for seated section creation";
            case STANDING_SECTION_CREATION -> "Grid definition is required for standing section creation";
        };
    }
}
