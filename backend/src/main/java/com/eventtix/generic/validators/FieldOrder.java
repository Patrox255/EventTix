package com.eventtix.generic.validators;

import jakarta.validation.Constraint;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = FieldOrderValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface FieldOrder {
    String firstField();
    String secondField();
    String message() default "First field must be before the second field";
    Class<?>[] groups() default {};
    Class<?>[] payload() default {};
}
