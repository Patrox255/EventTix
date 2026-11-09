package com.eventtix.order.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateOrderRequest {
    // User ID will be used to determine the cart that the order is being created for.
    @NotNull(message = "User ID is required")
    private Integer userId;
    @NotNull(message = "Billing details ID is required")
    private Long billingDetailsId;
}
