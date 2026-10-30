package com.eventtix.event.dtos;

import com.eventtix.event.entities.EventStatusEnum;
import com.eventtix.location.dtos.SearchResultsEventLocationDto;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class CheckoutTicketEventDetailsDto {
    private UUID id;
    private Instant startDatetime;
    private Instant endDatetime;
    private EventStatusEnum eventStatus;
    private SearchResultsEventLocationDto locationData;
    private String title;
    private String organizer;
}
