package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class CouldNotFindTheTicketInTheRequesterCartException extends FriendlyException {
    public CouldNotFindTheTicketInTheRequesterCartException(UUID ticketId) {
        super("Could not find the ticket with ID " + ticketId + " in your cart.", HttpStatus.NOT_FOUND);
    }
}
