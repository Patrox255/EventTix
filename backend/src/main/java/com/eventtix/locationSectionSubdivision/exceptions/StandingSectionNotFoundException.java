package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class StandingSectionNotFoundException extends FriendlyException {
    public StandingSectionNotFoundException() {
        super("The desired standing section was not found", HttpStatus.NOT_FOUND);
    }
    public StandingSectionNotFoundException(long id) {
        super("The desired standing section with id " + id + " was not found", HttpStatus.NOT_FOUND);
    }
}
