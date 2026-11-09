package com.eventtix.payment.dtos;

import com.eventtix.payment.PaymentEventType;
import lombok.AllArgsConstructor;
import lombok.Data;

// Provider-independent webhook event
@Data
@AllArgsConstructor
public class PaymentEvent {
    private PaymentEventType type;
    private String sessionId;
}
