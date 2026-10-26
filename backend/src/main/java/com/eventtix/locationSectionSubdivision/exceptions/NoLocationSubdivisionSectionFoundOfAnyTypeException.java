package com.eventtix.locationSectionSubdivision.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class NoLocationSubdivisionSectionFoundOfAnyTypeException extends FriendlyException {
    public NoLocationSubdivisionSectionFoundOfAnyTypeException() {
        super("No seated or standing section found based on the provided data!", HttpStatus.NOT_FOUND);
    }
    public NoLocationSubdivisionSectionFoundOfAnyTypeException(String sectionName) {
        super("Couldn't find either a seated or standing section with the name: " + sectionName + " within the desired subdivision", HttpStatus.NOT_FOUND);
    }
}
