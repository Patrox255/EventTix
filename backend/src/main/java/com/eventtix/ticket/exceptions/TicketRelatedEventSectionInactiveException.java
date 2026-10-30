package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;

public class TicketRelatedEventSectionInactiveException extends FriendlyException {
    public TicketRelatedEventSectionInactiveException(String sectionName) {
        super("The section '" + sectionName + "' related to this ticket is inactive.");
    }
}
