package com.eventtix.event.exceptions;

import com.eventtix.event.entities.EventStatusEnum;
import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class EventStatusNotFoundException extends FriendlyException {
    public EventStatusNotFoundException(EventStatusEnum eventStatusEnum) {
        super("Event status " + eventStatusEnum + " not found in the database.", HttpStatus.BAD_REQUEST);
    }

}
