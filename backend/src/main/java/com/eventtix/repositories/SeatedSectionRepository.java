package com.eventtix.repositories;

import com.eventtix.entities.SeatedSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SeatedSectionRepository extends JpaRepository<SeatedSection, Long> {
    Optional<SeatedSection> getSeatedSectionById(Long id);
}