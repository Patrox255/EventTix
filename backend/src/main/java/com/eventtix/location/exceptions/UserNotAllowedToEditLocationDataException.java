package com.eventtix.location.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class UserNotAllowedToEditLocationDataException extends FriendlyException {
    private static final String DEFAULT_MSG = "User is not allowed to edit location data";

    public UserNotAllowedToEditLocationDataException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
    public UserNotAllowedToEditLocationDataException() {
        super(DEFAULT_MSG, HttpStatus.FORBIDDEN);
    }
    public UserNotAllowedToEditLocationDataException(UserNotAllowedToEditLocationDataExceptionTypes type) {
        super(messageFor(type), HttpStatus.FORBIDDEN);
    }

    private static String messageFor(UserNotAllowedToEditLocationDataExceptionTypes type) {
        return switch (type) {
            case LOCATION_SUBDIVISION_ADDITION ->
                    "You are not allowed to add location subdivisions for this location";
        };
    }
}
