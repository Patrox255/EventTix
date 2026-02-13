package com.eventtix.exceptions.location;

import com.eventtix.entities.Seat;

public class InvalidSeatNumberException extends RuntimeException {
    public InvalidSeatNumberException(String message) {
        super(message);
    }
    public InvalidSeatNumberException() {
        super("Invalid seat number");
    }
    public InvalidSeatNumberException(Seat seat) {
        super("Invalid seat number for seat of coordinates: (row: " + seat.getCoordinateY() + ", col: " + seat.getCoordinateX()+"), current seat number: " + seat.getSeatNumber());
    }
}
