package com.eventtix.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "event_section")
public class EventSection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "standing_section_id")
    private StandingSection standingSection;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seated_section_id")
    private SeatedSection seatedSection;

    @ColumnDefault("0.00")
    @Column(name = "price")
    private BigDecimal price;

    @ColumnDefault("0.00")
    @Column(name = "discount")
    private BigDecimal discount;

    @Column(name = "max_tickets_number")
    private Integer maxTicketsNumber;

    @ColumnDefault("true")
    @Column(name = "active")
    private Boolean active = true;

}