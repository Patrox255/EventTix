package com.eventtix.order.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckoutRequest {
    @NotNull(message = "Billing details ID is required")
    private Long billingDetailsId;
}
