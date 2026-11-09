package com.eventtix.order.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
public class CheckoutResponse {
    UUID orderId;
    String checkoutUrl;
    Instant expiresAt;
}
