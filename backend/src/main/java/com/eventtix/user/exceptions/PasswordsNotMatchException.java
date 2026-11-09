package com.eventtix.user.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class PasswordsNotMatchException extends FriendlyException {
    public PasswordsNotMatchException() {
        super("Passwords do not match", HttpStatus.BAD_REQUEST);
    }
}
