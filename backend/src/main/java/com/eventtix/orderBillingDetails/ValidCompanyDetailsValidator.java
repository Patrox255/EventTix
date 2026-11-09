package com.eventtix.orderBillingDetails;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapperImpl;

public class ValidCompanyDetailsValidator implements ConstraintValidator<ValidCompanyDetails, CompanyDetailsAware> {
    private String companyNameField;
    private String taxIdField;

    @Override
    public void initialize(ValidCompanyDetails constraintAnnotation) {
        this.companyNameField = constraintAnnotation.companyNameField();
        this.taxIdField = constraintAnnotation.taxIdField();
    }

    @Override
    public boolean isValid(CompanyDetailsAware value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        var wrapper = new BeanWrapperImpl(value);
        String companyName = (String) wrapper.getPropertyValue(companyNameField);
        String taxId = (String) wrapper.getPropertyValue(taxIdField);

        boolean hasCompanyName = companyName != null && !companyName.isBlank();
        boolean hasTaxId = taxId != null && !taxId.isBlank();

        if (hasCompanyName && !hasTaxId) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Tax ID is required when company name is provided")
                    .addPropertyNode("taxId")
                    .addConstraintViolation();
            return false;
        } else if (!hasCompanyName && hasTaxId) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Company name is required when tax ID is provided")
                    .addPropertyNode("companyName")
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}
