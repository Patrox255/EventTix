package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class NotEnoughTicketsAvailableInStandingSectionException extends FriendlyException {
    public NotEnoughTicketsAvailableInStandingSectionException(String standingSectionName, long availableTicketsCount, long desiredTicketsCount) {
        super(String.format("Not enough tickets available in standing section '%s'. Available: %d, Desired: %d",
                standingSectionName, availableTicketsCount, desiredTicketsCount), HttpStatus.BAD_REQUEST);
    }
}
