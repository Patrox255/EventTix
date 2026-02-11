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

    @OneToMany(mappedBy = "seatedSection")
    private Set<EventSection> eventSections = new LinkedHashSet<>();

    @OneToMany(mappedBy = "seatedSection")
    private Set<Seat> seats = new LinkedHashSet<>();

}