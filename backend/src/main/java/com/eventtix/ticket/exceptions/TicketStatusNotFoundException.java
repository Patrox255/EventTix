package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import com.eventtix.ticket.entities.TicketStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

@Slf4j
public class TicketStatusNotFoundException extends FriendlyException {
    public TicketStatusNotFoundException(TicketStatusEnum ticketStatus) {
        log.error("Ticket status not found: {}", ticketStatus);
        super("Couldn't resolve the ticket at the server", HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
