package com.eventtix.exceptions.user;

public class PasswordsNotMatchException extends RuntimeException {
    public PasswordsNotMatchException() {
        super("Passwords do not match");
    }
}
