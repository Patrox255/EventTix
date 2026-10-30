package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import com.eventtix.locationSectionSubdivision.entities.Seat;
import com.eventtix.locationSectionSubdivision.entities.StandingSection;
import org.springframework.http.HttpStatus;

public class ReservationHasBeenMadeBySomeoneElseException extends FriendlyException {
    public ReservationHasBeenMadeBySomeoneElseException(StandingSection standingSection) {
        super("The requested standing section " + standingSection.getName() + " has already been fully reserved.", HttpStatus.BAD_REQUEST);
    }
    public ReservationHasBeenMadeBySomeoneElseException(Seat seat) {
        super("The requested seat " + seat.getSeatNumber() + " has already been reserved by someone else.", HttpStatus.BAD_REQUEST);
    }
}
