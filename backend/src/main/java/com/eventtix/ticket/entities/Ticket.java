package com.eventtix.ticket.entities;

import com.eventtix.event.entities.Event;
import com.eventtix.generic.Money;
import com.eventtix.locationSectionSubdivision.SectionType;
import com.eventtix.locationSectionSubdivision.entities.Seat;
import com.eventtix.locationSectionSubdivision.entities.StandingSection;
import com.eventtix.order.entities.Order;
import com.eventtix.user.entities.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "ticket")
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    // TODO: Managing the duration of the ticket reservation and automatically changing the status to CANCELLED if not
    //  paid within a certain time frame
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id")
    private TicketStatus ticketStatus;

    @ColumnDefault("0.00")
    @Column(name = "price")
    private BigDecimal price;

    @ColumnDefault("0.00")
    @Column(name = "discount")
    private BigDecimal discount;

    @Column(name = "reserved_until")
    private Instant reservedUntil;

    @Column(name = "qr_token")
    private String qrToken;

    @Column(name = "created_at", updatable = false, insertable = false)
    private Instant createdAt;

    public Money getEffectivePrice() {
        return Money.of(price).applyDiscount(discount);
    }

    public static BigDecimal getTotalEffectivePriceForTickets(List<Ticket> tickets) {
        return tickets.stream()
                .map(t -> t.getEffectivePrice().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public SectionType getSectionType() {
        return seat != null ? SectionType.SEATED : SectionType.STANDING;
    }

    public String getSectionName() {
        return seat != null ? seat.getSeatedSection().getName() : standingSection.getName();
    }
}