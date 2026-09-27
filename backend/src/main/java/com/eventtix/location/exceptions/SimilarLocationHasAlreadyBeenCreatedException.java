package com.eventtix.location.exceptions;

public class SimilarLocationHasAlreadyBeenCreatedException extends RuntimeException {
    public SimilarLocationHasAlreadyBeenCreatedException(String message) {
        super(message);
    }
    public SimilarLocationHasAlreadyBeenCreatedException() {
        super("A similar location has already been created.");
    }
}
