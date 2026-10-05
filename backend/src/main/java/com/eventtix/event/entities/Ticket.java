package com.eventtix.event.entities;

import com.eventtix.locationSectionSubdivision.entities.Seat;
import com.eventtix.locationSectionSubdivision.entities.StandingSection;
import com.eventtix.user.entities.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "ticket")
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id")
    private Seat seat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "standing_section_id")
    private StandingSection standingSection;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private Event event;

    // PAID, NOT_PAID - means the ticket is reserved but not paid yet,
    // CANCELLED, REFUNDED - means the ticket is no longer valid for entry
    // TODO: Managing the duration of the ticket reservation and automatically changing the status to CANCELLED if not
    //  paid within a certain time frame
    @ColumnDefault("'NOT_PAID'")
    @Column(name = "status")
    private String status;

    @ColumnDefault("0.00")
    @Column(name = "price")
    private BigDecimal price;

    @ColumnDefault("0.00")
    @Column(name = "discount")
    private BigDecimal discount;

}