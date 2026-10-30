package com.eventtix.ticket.dtos;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateTicketRequest {
    @NotNull(message = "Event ID is required")
    private UUID eventId;
    @Nullable
    private Long standingSectionId;
    @Nullable
    private Long seatId;
}
