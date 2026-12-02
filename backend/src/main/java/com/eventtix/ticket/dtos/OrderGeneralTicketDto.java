package com.eventtix.ticket.dtos;

import com.eventtix.event.dtos.CheckoutTicketEventDetailsDto;
import jakarta.annotation.Nullable;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class OrderGeneralTicketDto {
    private UUID id;
    private String sectionName;
    @Nullable
    private String seatNumber;
    private BigDecimal effectivePrice;
    private BigDecimal price;
    private BigDecimal discount;
    private CheckoutTicketEventDetailsDto eventDetails;
    private String qrToken;

}
