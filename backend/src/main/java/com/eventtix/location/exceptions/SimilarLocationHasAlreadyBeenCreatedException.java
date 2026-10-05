package com.eventtix.location.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class SimilarLocationHasAlreadyBeenCreatedException extends FriendlyException {
    public SimilarLocationHasAlreadyBeenCreatedException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
    public SimilarLocationHasAlreadyBeenCreatedException() {
        super("A similar location has already been created.", HttpStatus.BAD_REQUEST);
    }
}
