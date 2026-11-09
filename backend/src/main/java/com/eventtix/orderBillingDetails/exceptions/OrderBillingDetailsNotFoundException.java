package com.eventtix.orderBillingDetails.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

import java.math.BigInteger;

public class OrderBillingDetailsNotFoundException extends FriendlyException {
    public enum OrderBillingDetailsNotFoundExceptionType {
        GENERIC,
        OWNER_RELATED
    }

    public OrderBillingDetailsNotFoundException(OrderBillingDetailsNotFoundExceptionType type, Long orderBillingDetailsId) {
        super(
                switch (type) {
                    case GENERIC -> {
                        if (orderBillingDetailsId != null) {
                            yield "Order billing details with ID " + orderBillingDetailsId + " not found";
                        } else {
                            yield "Order billing details not found";
                        }
                    }
                    case OWNER_RELATED -> {
                        if (orderBillingDetailsId != null) {
                            yield "Order billing details with ID " + orderBillingDetailsId + " not found among your order billing details";
                        } else {
                            yield "The desired order billing details not found among your order billing details";
                        }
                    }
                },
                HttpStatus.NOT_FOUND
        );
    }

    public OrderBillingDetailsNotFoundException(OrderBillingDetailsNotFoundExceptionType type) {
        this(type, null);
    }
}
