package com.eventtix.payment.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class PaymentAlreadyInProgressException extends FriendlyException {
    public PaymentAlreadyInProgressException() {
        super("Your previous payment has already been completed and is being processed. Please check your orders in a moment.",
                HttpStatus.CONFLICT);
    }
}
