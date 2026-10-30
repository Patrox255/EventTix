package com.eventtix.event.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class SeatNotFoundWithinEventSectionsException extends FriendlyException {
    public SeatNotFoundWithinEventSectionsException() {
        super("The desired seat not found within event sections.", HttpStatus.BAD_REQUEST);
    }
    public SeatNotFoundWithinEventSectionsException(long id) {
        super("The desired seat with id " + id + " not found within event sections.", HttpStatus.BAD_REQUEST);
    }
}
