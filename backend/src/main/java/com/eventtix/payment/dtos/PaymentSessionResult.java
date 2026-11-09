package com.eventtix.payment.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PaymentSessionResult {
    private String sessionId;
    // That's the page the user has to be redirected in order to fulfill the payment
    private String url;
}
