package com.eventtix.event;

import com.eventtix.event.entities.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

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
}
