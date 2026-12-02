package com.eventtix.order.dtos;

import com.eventtix.order.entities.OrderStatusEnum;
import com.eventtix.payment.PaymentProviderType;
import com.eventtix.ticket.dtos.OrderGeneralTicketDto;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
public class UserOrderDetailsDto {
    private UUID id;
    private OrderStatusEnum status;
    private BigDecimal totalPrice;
    private PaymentProviderType paymentProvider;
    private Instant expiresAt;
    private String userOrderNumber;
    private List<OrderGeneralTicketDto> tickets;
}
