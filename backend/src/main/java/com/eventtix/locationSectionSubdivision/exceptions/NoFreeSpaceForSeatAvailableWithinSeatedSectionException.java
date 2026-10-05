package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class NoFreeSpaceForSeatAvailableWithinSeatedSectionException extends FriendlyException {
    public NoFreeSpaceForSeatAvailableWithinSeatedSectionException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
    public NoFreeSpaceForSeatAvailableWithinSeatedSectionException() {
        super("No free space for seat available within seated section", HttpStatus.BAD_REQUEST);
    }
}
