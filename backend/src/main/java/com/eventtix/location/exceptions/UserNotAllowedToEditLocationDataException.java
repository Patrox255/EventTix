package com.eventtix.location.exceptions;

public class UserNotAllowedToEditLocationDataException extends RuntimeException {
    private static final String DEFAULT_MSG = "User is not allowed to edit location data";

    public UserNotAllowedToEditLocationDataException(String message) {
        super(message);
    }
    public UserNotAllowedToEditLocationDataException() {
        super(DEFAULT_MSG);
    }
    public UserNotAllowedToEditLocationDataException(UserNotAllowedToEditLocationDataExceptionTypes type) {
        String msg = null;
        switch(type) {
            case LOCATION_SUBDIVISION_ADDITION -> msg = "You are not allowed to add location subdivisions for this location";
            default -> msg = DEFAULT_MSG;
        }
        super(msg);
    }
}
