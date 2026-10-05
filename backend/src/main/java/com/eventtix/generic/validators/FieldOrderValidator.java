package com.eventtix.generic.validators;

import jakarta.validation.ConstraintValidator;
import org.springframework.beans.BeanWrapperImpl;

public class FieldOrderValidator implements ConstraintValidator<FieldOrder, Object> {
    private String first;
    private String second;

    @Override
    public void initialize(FieldOrder annotation) {
        first = annotation.firstField();
        second = annotation.secondField();
    }

    @Override
    public boolean isValid(Object value, jakarta.validation.ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        var wrapper = new BeanWrapperImpl(value);
        Object firstValue = wrapper.getPropertyValue(first);
        Object secondValue = wrapper.getPropertyValue(second);
        if (firstValue == null || secondValue == null) {
            return true;
        }
        if (!(firstValue instanceof Comparable<?> comparableFirst)) {
            throw new IllegalArgumentException("Field %s must be Comparable".formatted(first));
        }

        @SuppressWarnings("unchecked")
        int comparison = ((Comparable<Object>)comparableFirst).compareTo(secondValue);
        if (comparison < 0) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode(second)
                .addConstraintViolation();
        return false;
    }
}
