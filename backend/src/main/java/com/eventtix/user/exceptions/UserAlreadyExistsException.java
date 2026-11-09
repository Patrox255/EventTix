package com.eventtix.user.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class UserAlreadyExistsException extends FriendlyException {
    public UserAlreadyExistsException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
    public UserAlreadyExistsException() {
        super("User with the given email or username already exists", HttpStatus.BAD_REQUEST);
    }
}
