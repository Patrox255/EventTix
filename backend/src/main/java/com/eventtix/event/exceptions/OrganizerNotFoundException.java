package com.eventtix.event.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class OrganizerNotFoundException extends FriendlyException {
    public OrganizerNotFoundException(UUID organizerId) {
        super("Organizer with ID " + organizerId + " not found.", HttpStatus.NOT_FOUND);
    }
    public OrganizerNotFoundException() {
        super("Organizer not found.", HttpStatus.NOT_FOUND);
    }
}
