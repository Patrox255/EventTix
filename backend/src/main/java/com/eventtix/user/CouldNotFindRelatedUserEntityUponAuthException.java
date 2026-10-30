package com.eventtix.user;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class CouldNotFindRelatedUserEntityUponAuthException extends FriendlyException {
    public CouldNotFindRelatedUserEntityUponAuthException() {
        super("Could not perform action on your account. Please log out and log back in.", HttpStatus.UNAUTHORIZED);
    }
}
