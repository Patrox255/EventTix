package com.eventtix.locationSectionSubdivision;

import com.eventtix.generic.ValidatorHelper;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class HexColorValidator implements ConstraintValidator<HexColor, String> {
    private static final Pattern HEX_PATTERN =  Pattern.compile("^#[0-9A-Fa-f]{6}$");

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {

        constraintValidatorContext.disableDefaultConstraintViolation();

        if (s==null) {
            ValidatorHelper.addViolation(constraintValidatorContext, "Color cannot be empty");
            return false;
        }

        boolean isNotEmpty = !s.isEmpty();
        boolean validLength = s.length() == 7;
        boolean isValid = HEX_PATTERN.matcher(s).matches();

        if (!isNotEmpty) {
            ValidatorHelper.addViolation(constraintValidatorContext, "Color cannot be empty");
        }
        if (!validLength) {
            ValidatorHelper.addViolation(constraintValidatorContext, "Color must consist of 7 characters");
        }
        if (!isValid) {
            ValidatorHelper.addViolation(constraintValidatorContext, "Color must be a valid hex code (e.g., #FFFFFF)");
        }

        return isNotEmpty && validLength && isValid;
    }
}
