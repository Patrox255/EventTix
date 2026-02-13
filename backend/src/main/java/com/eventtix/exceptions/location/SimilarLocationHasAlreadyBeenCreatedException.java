package com.eventtix.exceptions.location;

public class SimilarLocationHasAlreadyBeenCreatedException extends RuntimeException {
    public SimilarLocationHasAlreadyBeenCreatedException(String message) {
        super(message);
    }
    public SimilarLocationHasAlreadyBeenCreatedException() {
        super("A similar location has already been created.");
    }
}
