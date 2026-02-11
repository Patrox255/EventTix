package com.eventtix.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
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

    @OneToMany(mappedBy = "standingSection")
    private Set<EventSection> eventSections = new LinkedHashSet<>();

    @OneToMany(mappedBy = "standingSection")
    private Set<Ticket> tickets = new LinkedHashSet<>();

}