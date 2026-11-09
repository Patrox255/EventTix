package com.eventtix.payment.dtos;

import java.math.BigDecimal;

public record PaymentLineItemData(
        String productName,
        BigDecimal unitPrice,
        Long quantity
) {}
