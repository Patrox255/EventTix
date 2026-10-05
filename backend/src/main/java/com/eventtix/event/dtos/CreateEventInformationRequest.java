package com.eventtix.event.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateEventInformationRequest {
    @NotNull(message = "Title is required")
    private String title;
    @NotNull(message = "Summary is required")
    private String summary;
    @NotNull(message = "Detailed description is required")
    private String detailedDescription;

    private UUID eventId;
}
