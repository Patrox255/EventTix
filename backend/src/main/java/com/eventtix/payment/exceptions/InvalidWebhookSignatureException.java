package com.eventtix.payment.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class InvalidWebhookSignatureException extends FriendlyException {
    public InvalidWebhookSignatureException() {
        super("Invalid Webhook Signature", HttpStatus.BAD_REQUEST);
    }
}
