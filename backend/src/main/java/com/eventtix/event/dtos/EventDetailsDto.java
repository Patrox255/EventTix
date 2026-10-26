package com.eventtix.event.dtos;

import com.eventtix.event.entities.EventStatusEnum;
import com.eventtix.location.dtos.LocationBaseDto;
import com.eventtix.locationSectionSubdivision.dtos.LocationSectionSubdivisionGeneralInfoDto;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
public class EventDetailsDto {
    private UUID id;
    private String title;
    private String summary;
    private String detailedDescription;
    private Instant startDatetime;
    private Instant endDatetime;
    private Integer maxCapacity;
    private EventStatusEnum eventStatus;
    private LocationBaseDto location;
    private OrganizerDto organizer;
    private Long ticketsAvailable;
    private List<EventSectionDetailsDto> eventSections;
    private LocationSectionSubdivisionGeneralInfoDto locationSectionSubdivision;
}
