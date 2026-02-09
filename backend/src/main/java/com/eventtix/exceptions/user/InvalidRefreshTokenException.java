package com.eventtix.exceptions.user;

public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException(String message) {
        super(message);
    }
    public InvalidRefreshTokenException() {
        super("Invalid refresh token");
    }
}
