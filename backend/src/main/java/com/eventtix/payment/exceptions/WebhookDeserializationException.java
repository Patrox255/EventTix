package com.eventtix.payment.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class WebhookDeserializationException extends FriendlyException {
    public WebhookDeserializationException() {
        super("We could not deserialize the webhook payload.", HttpStatus.INTERNAL_SERVER_ERROR);
    }
    public WebhookDeserializationException(String message) {
        super(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
