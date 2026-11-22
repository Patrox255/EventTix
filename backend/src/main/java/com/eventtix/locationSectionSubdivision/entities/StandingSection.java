package com.eventtix.locationSectionSubdivision.entities;

import com.eventtix.event.entities.EventSection;
import com.eventtix.ticket.entities.Ticket;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@DynamicInsert
@Table(name = "standing_section")
public class StandingSection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "max_capacity")
    private Integer maxCapacity;

    @ColumnDefault("true")
    @Column(name = "active")
    private Boolean active = true;

    @Column(name = "color")
    private String color;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "occupied_cells", columnDefinition = "jsonb")
    private List<GridCell> gridCells = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_section_subdivision_id")
    private LocationSectionSubdivision locationSectionSubdivision;

    @OneToMany(mappedBy = "standingSection")
    private Set<EventSection> eventSections = new LinkedHashSet<>();

    @OneToMany(mappedBy = "standingSection")
    private Set<Ticket> tickets = new LinkedHashSet<>();
}