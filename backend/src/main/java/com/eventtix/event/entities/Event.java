package com.eventtix.event.entities;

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
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "event")
@DynamicInsert
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private UUID id;

    // Foreign key is here as Event Information is the required
    // entity to exist for an Event to exist. Therefore, with such setup we can set the Event Information fetching to
    // LAZY and only fetch it when needed.
    @OneToOne(mappedBy="event", cascade = CascadeType.ALL, orphanRemoval = true)
    @Setter(AccessLevel.NONE)
    private EventInformation eventInformation;

    @Column(name = "start_datetime")
    private Instant startDatetime;

    @Column(name = "end_datetime")
    private Instant endDatetime;

    @ManyToOne()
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
}