package com.eventtix.exceptions.location;

public class SeatedSectionNotFoundException extends RuntimeException {
    public SeatedSectionNotFoundException(String message) {
        super(message);
    }
    public SeatedSectionNotFoundException() {
        super("Seated section not found");
    }
}
