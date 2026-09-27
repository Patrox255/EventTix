package com.eventtix.locationSectionSubdivision.entities;

import com.eventtix.event.entities.EventSection;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.*;

@Getter
@Setter
@Entity
@DynamicInsert
@Table(name = "seated_section")
public class SeatedSection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name")
    private String name;

    @ColumnDefault("true")
    @Column(name = "active")
    private Boolean active = true;

    @Column(name="color")
    private String color;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name="grid_definition", columnDefinition = "jsonb")
    private GridDefinition gridDefinition;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name="occupied_cells", columnDefinition = "jsonb")
    private List<GridCell> gridCells = new ArrayList<>();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name="location_section_subdivision_id")
    private LocationSectionSubdivision locationSectionSubdivision;

    @OneToMany(mappedBy = "seatedSection")
    private Set<EventSection> eventSections = new LinkedHashSet<>();

    @OneToMany(mappedBy = "seatedSection", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<Seat> seats = new LinkedHashSet<>();

    public void addSeat(Seat seat) {
        seats.add(seat);
        seat.setSeatedSection(this);
    }

    // This method is intended to be used for validating if a seat with specific coordinates can be added to the seated section
    public boolean isValidSeat(Seat seat) {
        return seat.getCoordinateX() >= 0 && seat.getCoordinateX() < gridDefinition.x() &&
                seat.getCoordinateY() >= 0 && seat.getCoordinateY() < gridDefinition.y() &&
                !isCellOccupied(seat.getCoordinateX(), seat.getCoordinateY());
    }

    public boolean isCellOccupied(Integer x, Integer y) {
        return seats
                .stream()
                .anyMatch(s-> s.getCoordinateX().equals(x) && s.getCoordinateY().equals(y));
    }

    public List<Seat> getSeatsWithDefinedSeatNumber() {
        return seats
                .stream()
                .filter(s->s.getSeatNumber()!=null)
                .toList();
    }

    public int getTotalCapacity() {
        return seats.size();
    }
}