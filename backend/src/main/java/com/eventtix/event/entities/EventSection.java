package com.eventtix.event.entities;

import com.eventtix.generic.Money;
import com.eventtix.locationSectionSubdivision.entities.SeatedSection;
import com.eventtix.locationSectionSubdivision.entities.StandingSection;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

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

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "discount")
    private BigDecimal discount;

    @Column(name = "max_tickets_number")
    private Integer maxTicketsNumber;

    @ColumnDefault("true")
    @Column(name = "active")
    private Boolean active = true;

    public Money getEffectivePrice() {
        return Money.of(price).applyDiscount(discount);
    }

    // This method checks if the given standingSectionId or seatId matches the corresponding section in this EventSection.
    public boolean matches(Long standingSectionId, Long seatId) {
        if (standingSectionId != null && standingSection != null) {
            return standingSection.getId().equals(standingSectionId);
        } else if (seatId != null && seatedSection != null) {
            // seats are fetched using EAGER method within the seatedSection entity, therefore we can perform the check
            return seatedSection.getSeats().stream()
                    .anyMatch(seat -> seat.getId().equals(seatId));
        }
        return false;
    }

    public long getStandingSectionAvailableTicketsCount(long reservedSectionTicketsCount) {
        var overallStandingSectionTicketsCount = getMaxTicketsNumber();
        return overallStandingSectionTicketsCount - reservedSectionTicketsCount;
    }
}