package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class StandingSectionSoldOutException extends FriendlyException {
    public StandingSectionSoldOutException() {
        super("The standing section is sold out.", HttpStatus.BAD_REQUEST);
    }

    public StandingSectionSoldOutException(String standingSectionName) {
        super("The standing section " + standingSectionName + " is sold out.", HttpStatus.BAD_REQUEST);
    }
}
