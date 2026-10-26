package com.eventtix.event.dtos;

import com.eventtix.event.entities.EventStatus;
import com.eventtix.event.entities.EventStatusEnum;
import com.eventtix.location.dtos.SearchResultsEventLocationDto;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class SearchResultsEventDto {
    private UUID id;
    private Instant startDatetime;
    private Instant endDatetime;
    private EventStatusEnum eventStatus;
    private SearchResultsEventLocationDto locationData;
    private Integer maxCapacity;
    private String title;
    private String organizer;
}
