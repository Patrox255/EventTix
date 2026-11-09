package com.eventtix.payment.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class UnknownPaymentProviderException extends FriendlyException {
    public UnknownPaymentProviderException(String provider) {
        super("Unknown or not configured payment provider: " + provider, HttpStatus.NOT_FOUND);
    }
}
