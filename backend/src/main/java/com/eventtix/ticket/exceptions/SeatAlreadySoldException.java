package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class SeatAlreadySoldException extends FriendlyException {
    public SeatAlreadySoldException() {
        super("The seat has already been sold to someone else.", HttpStatus.BAD_REQUEST);
    }
    public SeatAlreadySoldException(String seatNumber) {
        super("The seat " + seatNumber + " has already been sold to someone else.", HttpStatus.BAD_REQUEST);
    }
}
