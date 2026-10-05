package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import com.eventtix.locationSectionSubdivision.entities.LocationSectionSubdivision;
import org.springframework.http.HttpStatus;

public class SeatedSectionNotFoundException extends FriendlyException {
    public SeatedSectionNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
    public SeatedSectionNotFoundException() {
        super("Seated section not found", HttpStatus.NOT_FOUND);
    }
    public SeatedSectionNotFoundException(Long id) {
        super("Seated section with id " + id + " not found", HttpStatus.NOT_FOUND);
    }
    public SeatedSectionNotFoundException(Long id, LocationSectionSubdivision locationSectionSubdivision) {
        super("Seated section with id " + id + " not found in location section subdivision with id " + locationSectionSubdivision.getId(),
                HttpStatus.NOT_FOUND);
    }
}
