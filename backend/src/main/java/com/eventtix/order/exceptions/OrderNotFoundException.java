package com.eventtix.order.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class OrderNotFoundException extends FriendlyException {

    public static final String DEFAULT_MSG = "Requested order not found!";

    public enum LOOKUP_TYPE {
        BY_ID,
        BY_PAYMENT_SESSION_ID
    }

    public OrderNotFoundException(LOOKUP_TYPE lookupType, String value) {
        var msg = switch (lookupType) {
            case BY_ID -> {
                if (value == null) {
                    yield DEFAULT_MSG;
                }
                yield "Order not found with ID: " + value;
            }
            case BY_PAYMENT_SESSION_ID -> {
                if (value == null) {
                    yield DEFAULT_MSG;
                }
                yield "Order not found with payment session ID: " + value;
            }
        };
        super(msg, HttpStatus.BAD_REQUEST);
    }

    public OrderNotFoundException() {
        super(DEFAULT_MSG, HttpStatus.BAD_REQUEST);
    }
}
