package com.eventtix.generic.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class FriendlyException extends RuntimeException {
    private final HttpStatus httpStatus;
    protected FriendlyException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
    protected FriendlyException(String message) {
        this(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
