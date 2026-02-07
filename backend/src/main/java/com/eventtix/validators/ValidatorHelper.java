package com.eventtix.validators;

import jakarta.validation.ConstraintValidatorContext;

public class ValidatorHelper {
    public static void addViolation(ConstraintValidatorContext context, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addConstraintViolation();
    }
}
