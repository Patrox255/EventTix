package com.eventtix.exceptions;

public class LocationNotFoundException extends RuntimeException {
    public LocationNotFoundException(String message) {
        super(message);
    }
    public LocationNotFoundException() {
        super("Location not found");
    }
}
