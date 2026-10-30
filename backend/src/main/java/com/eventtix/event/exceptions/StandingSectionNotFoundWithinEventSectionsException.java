package com.eventtix.event.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class StandingSectionNotFoundWithinEventSectionsException extends FriendlyException {
    public StandingSectionNotFoundWithinEventSectionsException() {
        super("The desired standing section not found within event sections.", HttpStatus.BAD_REQUEST);
    }
    public StandingSectionNotFoundWithinEventSectionsException(long id) {
        super("The desired standing section with id " + id + " not found within event sections.", HttpStatus.BAD_REQUEST);
    }
}
