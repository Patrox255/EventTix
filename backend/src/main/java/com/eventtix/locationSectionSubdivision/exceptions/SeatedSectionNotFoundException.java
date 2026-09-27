package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.locationSectionSubdivision.entities.LocationSectionSubdivision;

public class SeatedSectionNotFoundException extends RuntimeException {
    public SeatedSectionNotFoundException(String message) {
        super(message);
    }
    public SeatedSectionNotFoundException() {
        super("Seated section not found");
    }
    public SeatedSectionNotFoundException(Long id) {
        super("Seated section with id " + id + " not found");
    }
    public SeatedSectionNotFoundException(Long id, LocationSectionSubdivision locationSectionSubdivision) {
        super("Seated section with id " + id + " not found in location section subdivision with id " + locationSectionSubdivision.getId());
    }
}
