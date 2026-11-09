package com.eventtix.payment;

import com.eventtix.payment.exceptions.UnknownPaymentProviderException;

import java.util.Arrays;

public enum PaymentProviderType {
    STRIPE;

    // case-insensitive
    public static PaymentProviderType fromString(String value) {
        return Arrays.stream(values())
                .filter(type->type.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(()-> new UnknownPaymentProviderException(value));
    }
}
