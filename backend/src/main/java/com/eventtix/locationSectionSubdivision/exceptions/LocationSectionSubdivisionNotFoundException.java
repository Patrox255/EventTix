package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class LocationSectionSubdivisionNotFoundException extends FriendlyException {
    public LocationSectionSubdivisionNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
    public LocationSectionSubdivisionNotFoundException() {
        super("Location section subdivision not found", HttpStatus.NOT_FOUND);
    }
    public LocationSectionSubdivisionNotFoundException(Long id) {
        super("Location section subdivision with id " + id + " not found", HttpStatus.NOT_FOUND);
    }
}
