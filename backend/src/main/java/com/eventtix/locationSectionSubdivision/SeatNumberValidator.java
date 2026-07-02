package com.eventtix.locationSectionSubdivision;

import com.eventtix.generic.ValidatorHelper;
import com.eventtix.locationSectionSubdivision.entities.Seat;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class SeatNumberValidator implements ConstraintValidator<SeatNumber, String> {
    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (s == null) {
            return true;
        }
        if (!Seat.isSeatNumberValid(s)) {
            ValidatorHelper.addViolation(constraintValidatorContext, "Seat number must be in the format of a letter followed by a number, e.g., A1, B2, etc.");
            return false;
        }
        return true;
    }
}
