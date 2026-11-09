package com.eventtix.orderBillingDetails;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidCompanyDetailsValidator.class)
public @interface ValidCompanyDetails {
    String companyNameField() default "companyName";
    String taxIdField() default "taxId";
    String message() default "Tax ID is required when company name is provided";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
