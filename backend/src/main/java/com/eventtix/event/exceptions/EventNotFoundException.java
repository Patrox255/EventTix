package com.eventtix.event.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class EventNotFoundException extends FriendlyException {
    public EventNotFoundException(UUID eventId) {
        super("Event not found: " + eventId, HttpStatus.NOT_FOUND);
    }
    public EventNotFoundException() {
        super("Event not found", HttpStatus.NOT_FOUND);
    }
}
