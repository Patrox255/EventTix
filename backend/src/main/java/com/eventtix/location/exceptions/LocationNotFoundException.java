package com.eventtix.location.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class LocationNotFoundException extends FriendlyException {
    public LocationNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
    public LocationNotFoundException() {
        super("Location not found", HttpStatus.NOT_FOUND);
    }
    public LocationNotFoundException(UUID locationId) {
        super("Location not found with id: " + locationId, HttpStatus.NOT_FOUND);
    }
}
