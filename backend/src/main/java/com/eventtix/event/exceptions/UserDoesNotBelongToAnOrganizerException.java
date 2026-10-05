package com.eventtix.event.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public class UserDoesNotBelongToAnOrganizerException extends FriendlyException {
    public UserDoesNotBelongToAnOrganizerException(boolean isCurrentUser, UUID organizerId, Integer userId) {
        String msg = isCurrentUser ? String.format("You do not belong to organizer with id %s", organizerId)
                : String.format("User with id %s does not belong to organizer with id %s", userId, organizerId);
        super(msg, HttpStatus.FORBIDDEN);
    }
    public UserDoesNotBelongToAnOrganizerException(boolean isCurrentUser) {
        String msg = isCurrentUser ? "You do not belong to the specified organizer" : "The provided user does not belong to the specified organizer";
        super(msg, HttpStatus.FORBIDDEN);
    }
}
