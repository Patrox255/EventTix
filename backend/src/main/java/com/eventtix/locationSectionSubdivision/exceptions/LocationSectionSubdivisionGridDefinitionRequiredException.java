package com.eventtix.locationSectionSubdivision.exceptions;

public class LocationSectionSubdivisionGridDefinitionRequiredException extends RuntimeException {
    public LocationSectionSubdivisionGridDefinitionRequiredException(String message) {
        super(message);
    }
    public LocationSectionSubdivisionGridDefinitionRequiredException() {
        super("Grid definition is required for location section subdivisions");
    }
    public LocationSectionSubdivisionGridDefinitionRequiredException(LocationSectionSubdivisionGridDefinitionRequiredExceptionTypes type) {
        String msg = null;
        switch(type) {
            case SEATED_SECTION_CREATION -> msg = "Grid definition is required for seated section creation";
            case STANDING_SECTION_CREATION -> msg = "Grid definition is required for standing section creation";
        }
        super(msg);
    }
}
