package com.eventtix.exceptions.location;

import java.util.UUID;

public class LocationNotFoundException extends RuntimeException {
    public LocationNotFoundException(String message) {
        super(message);
    }
    public LocationNotFoundException() {
        super("Location not found");
    }
    public LocationNotFoundException(UUID locationId) {
        super("Location not found with id: " + locationId);
    }
}
