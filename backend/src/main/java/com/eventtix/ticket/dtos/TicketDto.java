package com.eventtix.ticket.dtos;

import com.eventtix.event.dtos.CheckoutTicketEventDetailsDto;
import com.eventtix.locationSectionSubdivision.dtos.SeatDto;
import com.eventtix.locationSectionSubdivision.dtos.SeatedSectionDto;
import com.eventtix.locationSectionSubdivision.dtos.StandingSectionDto;
import com.eventtix.ticket.entities.TicketStatusEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
public class TicketDto {
    private UUID id;
    private SeatedSectionDto seatedSectionDetails;
    private SeatDto seatDetails;
    private StandingSectionDto standingSectionDetails;
    private CheckoutTicketEventDetailsDto eventDetails;
    private TicketStatusEnum status;
    private BigDecimal effectivePrice;
    private BigDecimal price;
    private BigDecimal discount;
    private Instant reservedUntil;

}
