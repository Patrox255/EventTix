package com.eventtix.locationSectionSubdivision.exceptions;

public class LocationSectionSubdivisionNotFoundException extends RuntimeException {
    public LocationSectionSubdivisionNotFoundException(String message) {
        super(message);
    }
    public LocationSectionSubdivisionNotFoundException() {
        super("Location section subdivision not found");
    }
    public LocationSectionSubdivisionNotFoundException(Long id) {
        super("Location section subdivision with id " + id + " not found");
    }
}
