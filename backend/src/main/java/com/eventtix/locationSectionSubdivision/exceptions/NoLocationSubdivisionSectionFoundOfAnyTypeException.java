package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class NoLocationSubdivisionSectionFoundOfAnyTypeException extends FriendlyException {
    public NoLocationSubdivisionSectionFoundOfAnyTypeException() {
        super("No seated or standing sections found based on the provided data!", HttpStatus.NOT_FOUND);
    }
}
