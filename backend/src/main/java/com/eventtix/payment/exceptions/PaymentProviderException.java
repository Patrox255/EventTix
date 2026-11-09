package com.eventtix.payment.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class PaymentProviderException extends FriendlyException {
    public PaymentProviderException() {
        super("We could not contact the payment provider. Please try again in a moment", HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
