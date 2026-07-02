package com.eventtix.user.auth;

public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException(String message) {
        super(message);
    }
    public InvalidRefreshTokenException() {
        super("Invalid refresh token");
    }
}
