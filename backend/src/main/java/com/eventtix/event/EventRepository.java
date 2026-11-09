package com.eventtix.event;

import com.eventtix.event.entities.Event;
import com.eventtix.event.entities.EventStatusEnum;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID>, JpaSpecificationExecutor<Event> {
    @EntityGraph(attributePaths = {"locationSectionSubdivision", "location", "eventInformation", "eventInformation.organizer"})
    Page<Event> findAll(Specification<Event> spec, Pageable pageable);
    @EntityGraph(attributePaths = {
        "locationSectionSubdivision",
        "eventInformation",
        "location",
        "eventInformation.organizer",
        "eventSections",
        "eventSections.seatedSection",
        "eventSections.seatedSection.seats",
        "eventSections.standingSection"
    })
    Optional<Event> findWithAllDetailsById(UUID id);
    @EntityGraph(attributePaths = {
        "eventSections",
        "eventSections.seatedSection",
        "eventSections.standingSection",
        "eventInformation",
    })
    Optional<Event> findForTicketsManagementById(UUID id);
    @Query("""
        SELECT e.eventInformation.title FROM Event e
        WHERE e.id IN :eventIds AND e.eventStatus.name != :activeEventStatus
    """)
    List<String> getTitlesOfEventsNotAllowingForNewTicketsByEventIds(List<UUID> eventIds, EventStatusEnum activeEventStatus);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :eventId")
    Optional<Event> findByIdForUpdate(UUID eventId);
}
