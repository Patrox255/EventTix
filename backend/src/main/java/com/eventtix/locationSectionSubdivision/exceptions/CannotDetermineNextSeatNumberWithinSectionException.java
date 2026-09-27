package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.locationSectionSubdivision.entities.Seat;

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
