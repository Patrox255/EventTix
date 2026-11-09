package com.eventtix.event.dtos;

import com.eventtix.event.entities.EventStatus;
import com.eventtix.event.entities.EventStatusEnum;
import com.eventtix.generic.validators.FieldOrder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@FieldOrder(
        firstField = "startDatetime",
        secondField = "endDatetime",
        message = "Event start date must be before end date"
)
public class CreateEventRequest {
    @NotNull(message = "Start datetime is required")
    @Future(message = "Start datetime must be in the future")
    private Instant startDatetime;
    @NotNull(message = "End datetime is required")
    @Future(message = "End datetime must be in the future")
    private Instant endDatetime;
    // If null then the database-first approach will set the default value to DRAFT
    private EventStatusEnum eventStatusEnum;
    @NotNull(message = "Location section subdivision ID is required")
    private Long locationSectionSubdivisionId;
    @NotNull(message = "Organizer ID is required")
    private UUID organizerId;
    @Valid
    @NotNull(message = "Event information is required")
    private CreateEventInformationRequest eventInformation;
    @Valid
    @Size(min = 1, message = "At least one event section is required")
    private List<@Valid CreateEventSectionRequest> eventSectionRequests = new ArrayList<>();
}
