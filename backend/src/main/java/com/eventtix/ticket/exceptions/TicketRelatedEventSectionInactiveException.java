package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class TicketRelatedEventSectionInactiveException extends FriendlyException {
    public TicketRelatedEventSectionInactiveException(String sectionName) {
        super("The section '" + sectionName + "' related to this ticket is inactive.", HttpStatus.BAD_REQUEST);
    }
}
