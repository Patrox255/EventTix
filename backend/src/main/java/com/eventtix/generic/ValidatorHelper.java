package com.eventtix.generic;

import jakarta.validation.ConstraintValidatorContext;

public class ValidatorHelper {
    public static void addViolation(ConstraintValidatorContext context, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addConstraintViolation();
    }
}
