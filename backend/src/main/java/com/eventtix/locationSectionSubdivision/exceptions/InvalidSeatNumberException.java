package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import com.eventtix.locationSectionSubdivision.entities.Seat;
import org.springframework.http.HttpStatus;

public class InvalidSeatNumberException extends FriendlyException {
    public InvalidSeatNumberException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
    public InvalidSeatNumberException() {
        super("Invalid seat number", HttpStatus.BAD_REQUEST);
    }
    public InvalidSeatNumberException(Seat seat) {
        super("Invalid seat number for seat of coordinates: (row: " + seat.getCoordinateY() + ", col: " + seat.getCoordinateX()+"), current seat number: " + seat.getSeatNumber(),
                HttpStatus.BAD_REQUEST);
    }
}
