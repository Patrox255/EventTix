package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class TicketRelatedEventSectionNotFoundException extends FriendlyException {
    public TicketRelatedEventSectionNotFoundException() {
        super("Ticket related event section not found", HttpStatus.BAD_REQUEST);
    }
}
