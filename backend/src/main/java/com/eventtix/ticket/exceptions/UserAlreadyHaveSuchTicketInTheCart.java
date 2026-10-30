package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import com.eventtix.ticket.dtos.CreateTicketRequest;
import org.springframework.http.HttpStatus;

public class UserAlreadyHaveSuchTicketInTheCart extends FriendlyException {
    public UserAlreadyHaveSuchTicketInTheCart(CreateTicketRequest request) {
        super("User already has a ticket for event " + request.getEventId() + " in the cart.", HttpStatus.BAD_REQUEST);
    }
}
