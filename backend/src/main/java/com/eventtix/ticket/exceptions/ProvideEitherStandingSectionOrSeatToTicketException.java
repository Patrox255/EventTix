package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class ProvideEitherStandingSectionOrSeatToTicketException extends FriendlyException {
    public ProvideEitherStandingSectionOrSeatToTicketException() {
        super("Either standing section or seat must be provided", HttpStatus.BAD_REQUEST);
    }
}
