package com.eventtix.locationSectionSubdivision;

import jakarta.validation.Constraint;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SeatNumberValidator.class)
public @interface SeatNumber {
    String message() default "Invalid seat number";
    Class<?>[] groups() default {};
    Class<?>[] payload() default {};
}
