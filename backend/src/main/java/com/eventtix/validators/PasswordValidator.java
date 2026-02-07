package com.eventtix.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordValidator implements ConstraintValidator<Password, String>
     {
         @Override
         public boolean isValid(String password, ConstraintValidatorContext constraintValidatorContext) {
             if (password == null) {
                 return false;
             }

             constraintValidatorContext.disableDefaultConstraintViolation();
             boolean isValid = false;

             boolean isEmpty = password.strip().isEmpty();
             boolean isAtLeast8Chars = password.length() >= 8;
             boolean hasUppercase = password.chars().anyMatch(Character::isUpperCase);
             boolean hasLowercase = password.chars().anyMatch(Character::isLowerCase);
             boolean hasDigit = password.chars().anyMatch(Character::isDigit);
             boolean hasSpecialChar = password.matches(".*\\W.*");

             if (!isEmpty) {
                 ValidatorHelper.addViolation(constraintValidatorContext, "Password cannot be empty");
             } else if (!isAtLeast8Chars) {
                 ValidatorHelper.addViolation(constraintValidatorContext, "Password must be at least 8 characters long");
             } else if (!hasUppercase) {
                 ValidatorHelper.addViolation(constraintValidatorContext, "Password must contain at least one uppercase letter");
             } else if (!hasLowercase) {
                 ValidatorHelper.addViolation(constraintValidatorContext, "Password must contain at least one lowercase letter");
             } else if (!hasDigit) {
                 ValidatorHelper.addViolation(constraintValidatorContext, "Password must contain at least one digit");
             } else if (!hasSpecialChar) {
                 ValidatorHelper.addViolation(constraintValidatorContext, "Password must contain at least one special character");
             } else {
                 isValid = true;
             }

             return isValid;
         }
     }
