package com.eventtix.event;

import com.eventtix.event.entities.Event;
import com.eventtix.event.entities.EventSection;
import com.eventtix.ticket.entities.Ticket;
import com.eventtix.location.LocationSpec;
import com.eventtix.ticket.entities.TicketStatusEnum;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

@Slf4j
@AllArgsConstructor
public class EventSpec {
    public static Specification<Event> hasTitleLike(String title) {
        return (root, query, cb)-> {
            if (title == null || title.isBlank()) {
                return null;
            }
            String pattern = "%" + title.toLowerCase() + "%";
            return cb.like(cb.lower(root.get("eventInformation").get("title")), pattern);
        };
    }
    public static Specification<Event> hasOrganizerLike(String organizer) {
        return (root, query, cb)-> {
            if (organizer == null || organizer.isBlank()) {
                return null;
            }
            String pattern = "%" + organizer.toLowerCase() + "%";
            return cb.like(cb.lower(root.get("eventInformation").get("organizer").get("name")), pattern);
        };
    }
    public static Specification<Event> hasStartDatetimeAfter(Instant startDatetimeFrom) {
        return (root, query, cb) -> {
            if (startDatetimeFrom == null) {
                return null;
            }
            return cb.greaterThanOrEqualTo(root.get("startDatetime"), startDatetimeFrom);
        };
    }
    public static Specification<Event> hasStartDatetimeBefore(Instant startDatetimeTo) {
        return (root, query, cb) -> {
            if (startDatetimeTo == null) {
                return null;
            }
            return cb.lessThanOrEqualTo(root.get("startDatetime"), startDatetimeTo);
        };
    }
    public static Specification<Event> hasLocationNameLike(String locationName) {
        return (root, query, cb) -> {
            if (locationName == null || locationName.isBlank()) {
                return null;
            }
            String pattern = "%" + locationName.toLowerCase() + "%";
            return cb.like(cb.lower(root.get("location").get("name")), pattern);
        };
    }
    public static Specification<Event> hasLocationCityLike(String city) {
        return (root, query, cb) -> {
            if (city == null || city.isBlank()) {
                return null;
            }
            String pattern = "%" + city.toLowerCase() + "%";
            return cb.like(cb.lower(root.get("location").get("city")), pattern);
        };
    }
    public static Specification<Event> hasMinimumCapacity(Integer minCapacity) {
        return (root, query, cb) -> {
            if (minCapacity == null) {
                return null;
            }

            return cb.greaterThanOrEqualTo(root.get("maxCapacity"), minCapacity);
        };
    }
    public static Specification<Event> hasMinimumLeftTickets(Integer minLeftTickets) {
        return (root, query, cb) -> {
            if (minLeftTickets == null) {
                return null;
            }

            // First, we need to calculate the max number of tickets available throughout all the event subdivision
            // sections.
            var maxTicketsSubquery = query.subquery(Long.class);
            var eventSectionRoot = maxTicketsSubquery.from(EventSection.class);
            maxTicketsSubquery.select(
                    cb.coalesce(
                            cb.sum(eventSectionRoot.get("maxTicketsNumber")),
                            0L
                    )
            );
            maxTicketsSubquery.where(
                    cb.equal(
                            eventSectionRoot.get("event"), root
                    )
            );

            // Then, we need to calculate the number of tickets that have already been sold for this event.
            var ticketSubquery = query.subquery(Long.class);
            var ticketRoot = ticketSubquery.from(Ticket.class);

            ticketSubquery.select(cb.count(ticketRoot));
            ticketSubquery.where(
                    cb.and(
                        cb.equal(ticketRoot.get("event"), root),
                        cb.or(
                                cb.equal(ticketRoot.get("ticketStatus").get("name"), TicketStatusEnum.PAID),
                                cb.and(
                                        cb.equal(ticketRoot.get("ticketStatus").get("name"), TicketStatusEnum.NOT_PAID),
                                        cb.isNotNull(ticketRoot.get("reservedUntil")),
                                        cb.greaterThan(ticketRoot.get("reservedUntil"), Instant.now())
                                )
                        )
                    )
            );
            log.info("Max tickets subquery res: {}", maxTicketsSubquery);
            log.info("Ticket subquery res: {}", ticketSubquery);
            log.info("Min left tickets: {}", minLeftTickets);
            log.info("Available tickets for event: {}", cb.diff(maxTicketsSubquery, ticketSubquery));
            return cb.greaterThanOrEqualTo(
                    cb.diff(
                            maxTicketsSubquery,
                            ticketSubquery
                    ),
                    minLeftTickets.longValue()
            );
        };
    }
    public static Specification<Event> isLocationWithinSpecificRadius(Point point, Double radiusInKm) {
        return LocationSpec.isCoordinatesLocationWithinSpecificRadius(point, radiusInKm,
                (root, query, cb) -> root.get("location").get("location"));
    }
}
