package com.eventtix.event.exceptions;

public class NoFreeSpaceForSeatAvailableWithinSeatedSectionException extends RuntimeException {
    public NoFreeSpaceForSeatAvailableWithinSeatedSectionException(String message) {
        super(message);
    }
    public NoFreeSpaceForSeatAvailableWithinSeatedSectionException() {
        super("No free space for seat available within seated section");
    }
}
