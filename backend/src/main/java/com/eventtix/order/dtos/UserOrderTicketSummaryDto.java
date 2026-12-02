package com.eventtix.order.dtos;

import com.eventtix.event.dtos.CheckoutTicketEventDetailsDto;
import com.eventtix.order.entities.OrderStatusEnum;
import com.eventtix.orderBillingDetails.entities.OrderBillingDetailsSnapshot;
import com.eventtix.payment.PaymentProviderType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
public class UserOrderTicketSummaryDto {
    private UUID id;
    private OrderStatusEnum status;
    private BigDecimal totalPrice;
    private PaymentProviderType paymentProvider;
    private Instant expiresAt;
    private String userOrderNumber;
    private OrderBillingDetailsSnapshot billingDetails;
    private CheckoutTicketEventDetailsDto eventDetails;
}
