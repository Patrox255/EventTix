package com.eventtix.exceptions.location;

public class LocationSectionSubdivisionNotFoundException extends RuntimeException {
    public LocationSectionSubdivisionNotFoundException(String message) {
        super(message);
    }
    public LocationSectionSubdivisionNotFoundException() {
        super("Location section subdivision not found");
    }
}
