package com.eventtix.event.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class EventStatusDoesNotAllowForNewTicketsException extends FriendlyException {
    public EventStatusDoesNotAllowForNewTicketsException(String eventName) {
        super("The event " + eventName + " is not in a status that allows for new tickets to be created.", HttpStatus.BAD_REQUEST);
    }
}
