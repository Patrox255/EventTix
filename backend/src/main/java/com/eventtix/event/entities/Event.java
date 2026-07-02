package com.eventtix.event.entities;

import com.eventtix.location.entities.Location;
import com.eventtix.locationSectionSubdivision.entities.LocationSectionSubdivision;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "event")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="id")
    @MapsId
    private EventInformation eventInformation;

    @Column(name = "start_datetime")
    private Instant startDatetime;

    @Column(name = "end_datetime")
    private Instant endDatetime;

    @ColumnDefault("'ACTIVE'")
    @Column(name = "status")
    private String status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_section_subdivision_id")
    private LocationSectionSubdivision locationSectionSubdivision;

    @OneToMany(mappedBy = "event")
    private Set<EventSection> eventSections = new LinkedHashSet<>();

}