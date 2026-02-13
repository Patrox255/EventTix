package com.eventtix.exceptions.location;

import com.eventtix.entities.Seat;

public class CannotDetermineNextSeatNumberWithinSectionException extends RuntimeException {
    public CannotDetermineNextSeatNumberWithinSectionException(String message) {
        super(message);
    }
    public CannotDetermineNextSeatNumberWithinSectionException() {
        super("Cannot determine next seat number within section");
    }
    public CannotDetermineNextSeatNumberWithinSectionException(Seat seat) {
        super("Cannot determine next seat number within section for seat of coordinates: (row: " + seat.getCoordinateY() + ", col: " + seat.getCoordinateX()+")");
    }
}
