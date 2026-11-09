package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class ReservationExpiredException extends FriendlyException {
    public ReservationExpiredException() {
        super("Your ticket reservation has expired or does not exist. Please go back to the cart and start reservation again", HttpStatus.CONFLICT);
    }
}
