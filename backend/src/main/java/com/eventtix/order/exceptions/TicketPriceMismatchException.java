package com.eventtix.order.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

@Getter
public class TicketPriceMismatchException extends FriendlyException {
    public Map<String, List<String>> mismatches;

    public TicketPriceMismatchException(Map<String, List<String>> mismatches) {
        this.mismatches = mismatches;
        super("Ticket price mismatch detected. Please review the ticket prices and try again.", HttpStatus.BAD_REQUEST);
    }
}
