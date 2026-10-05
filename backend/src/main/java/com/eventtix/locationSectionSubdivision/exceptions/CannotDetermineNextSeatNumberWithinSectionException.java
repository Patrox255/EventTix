package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import com.eventtix.locationSectionSubdivision.entities.Seat;
import org.springframework.http.HttpStatus;

public class CannotDetermineNextSeatNumberWithinSectionException extends FriendlyException {
    public CannotDetermineNextSeatNumberWithinSectionException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
    public CannotDetermineNextSeatNumberWithinSectionException() {
        super("Cannot determine next seat number within section", HttpStatus.BAD_REQUEST);
    }
    public CannotDetermineNextSeatNumberWithinSectionException(Seat seat) {
        super("Cannot determine next seat number within section for seat of coordinates: (row: " + seat.getCoordinateY() + ", col: " + seat.getCoordinateX()+")",
                HttpStatus.BAD_REQUEST);
    }
}
