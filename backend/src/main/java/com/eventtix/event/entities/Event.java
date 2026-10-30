package com.eventtix.event.entities;

import com.eventtix.event.exceptions.StandingSectionNotFoundWithinEventSectionsException;
import com.eventtix.location.entities.Location;
import com.eventtix.locationSectionSubdivision.entities.LocationSectionSubdivision;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicInsert;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "event")
@DynamicInsert
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    // Inside the EventInformation class its id is the same as the Event class id, therefore its existence is only possible
    // when the related Event entity exists.
    @OneToOne(mappedBy="event", cascade = CascadeType.ALL, orphanRemoval = true)
    @Setter(AccessLevel.NONE)
    private EventInformation eventInformation;

    @Column(name = "start_datetime")
    private Instant startDatetime;

    @Column(name = "end_datetime")
    private Instant endDatetime;

    // This value is based on the max capacity calculated not only from the location section subdivision but also from
    // the event sections that are created for this event, as the event sections can have a max tickets number that is lower
    // than the max capacity of the related section within the subdivision.
    @Column(name = "max_capacity")
    private Integer maxCapacity;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "status_id")
    private EventStatus eventStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_section_subdivision_id")
    private LocationSectionSubdivision locationSectionSubdivision;

    @OneToMany(mappedBy = "event", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE}, orphanRemoval = true)
    private Set<EventSection> eventSections = new LinkedHashSet<>();

    public void setEventInformation(EventInformation eventInformation) {
        this.eventInformation = eventInformation;
        if (eventInformation != null) {
            eventInformation.setEvent(this);
        }
    }

    public void addEventSection(EventSection eventSection) {
        eventSections.add(eventSection);
        eventSection.setEvent(this);
    }

    public void recalculateMaxCapacity() {
        if (locationSectionSubdivision != null) {
            int subdivisionMaxCapacity = locationSectionSubdivision.getMaxCapacity();
            int eventSectionsMaxCapacity = eventSections.stream()
                    .mapToInt(EventSection::getMaxTicketsNumber)
                    .sum();
            this.maxCapacity = Math.min(subdivisionMaxCapacity, eventSectionsMaxCapacity);
        } else {
            this.maxCapacity = null;
        }
    }

    public long getAvailableTickets(int reservedTicketsCount) {
        var overallTicketsCount = eventSections.stream()
                .mapToInt(EventSection::getMaxTicketsNumber)
                .sum();
        return overallTicketsCount - reservedTicketsCount;
    }

    public long getEventStandingSectionAvailableTickets(int reservedSectionTicketsCount, long standingSectionId) {
        var relatedEventSection = eventSections.stream()
                .filter(eventSection -> eventSection.getStandingSection() != null && eventSection.getStandingSection().getId() == standingSectionId)
                .findFirst()
                .orElseThrow(()->new StandingSectionNotFoundWithinEventSectionsException(standingSectionId));

        var overallStandingSectionTicketsCount = relatedEventSection.getMaxTicketsNumber();
        return overallStandingSectionTicketsCount - reservedSectionTicketsCount;
    }

    public record EventSectionsTypesDistributionInfo(List<Long> eventStandingSectionIds, List<Long> eventSeatedSectionIds) {}
    // In order to utilize this method it is required to fetch the event with its eventSections, and for each
    // eventSection its seatedSection and standingSection.
    public EventSectionsTypesDistributionInfo getEventSectionsTypesDistributionInfoForEventWithSectionsData() {
        return new EventSectionsTypesDistributionInfo(
                eventSections.stream()
                        .filter(eventSection -> eventSection.getStandingSection() != null)
                        .map(eventSection -> eventSection.getStandingSection().getId())
                        .toList(),
                eventSections.stream()
                        .filter(eventSection -> eventSection.getSeatedSection() != null)
                        .map(eventSection -> eventSection.getSeatedSection().getId())
                        .toList()
        );
    }

    public boolean isTheStatusValidForNewTicketsCreation() {
        return eventStatus != null && eventStatus.getName().equals(EventStatusEnum.ACTIVE);
    }
}