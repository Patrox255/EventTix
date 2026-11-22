package com.eventtix.payment;

public enum PaymentEventType {
    PAID,
    EXPIRED,
    FAILED // delayed payment was rejected after checkout was completed
}
