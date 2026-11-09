package com.eventtix.orderBillingDetails;

import com.eventtix.orderBillingDetails.dtos.CreateOrderBillingDetailsRequest;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public class BillingAddressValidator implements ConstraintValidator<BillingAddress, CreateOrderBillingDetailsRequest> {
    private static final PhoneNumberUtil PHONE_UTIL = PhoneNumberUtil.getInstance();
    private static final Set<String> COUNTRIES_REQUIRING_STATE = Set.of("US", "CA", "AU", "BR", "IN");
    // Countries lacking a specific postal code format allow for a more flexible validation.
    private static final Map<String, Pattern> POSTAL_PATTERNS = Map.of(
        "PL", Pattern.compile("^\\d{2}-\\d{3}$"),
        "US", Pattern.compile("^\\d{5}(-\\d{4})?$"),
        "DE", Pattern.compile("^\\d{5}$")
    );

    @Override
    public boolean isValid(CreateOrderBillingDetailsRequest value, ConstraintValidatorContext context) {
        context.disableDefaultConstraintViolation();
        boolean valid = true;

        if (!Arrays.asList(Locale.getISOCountries()).contains(value.getCountry())) {
            addViolation(context, "country", "Country must be a valid ISO 3166-1 alpha-2 country code");
            valid = false;
        }

        try {
            Phonenumber.PhoneNumber parsedNumber = PHONE_UTIL.parse(value.getPhoneNumber(), value.getCountry());
            if (!PHONE_UTIL.isValidNumber(parsedNumber)) {
                addViolation(context, "phoneNumber", "Phone number is not valid for the specified country");
                valid = false;
            }
        } catch (NumberParseException e) {
            addViolation(context, "phoneNumber", "Invalid phone number format");
            valid = false;
        }

        Pattern p = POSTAL_PATTERNS.get(value.getCountry());
        if (p != null && !p.matcher(value.getPostalCode()).matches()) {
            addViolation(context, "postalCode", "Postal code is not valid for the specified country");
            valid = false;
        }

        if (COUNTRIES_REQUIRING_STATE.contains(value.getCountry()) && (value.getState() == null || value.getState().isBlank())) {
            addViolation(context, "state", "State is required for the specified country");
            valid = false;
        }

        return valid;
    }

    private void addViolation(ConstraintValidatorContext ctx, String field, String message) {
        ctx.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
