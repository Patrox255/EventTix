package com.eventtix.repositories;

import com.eventtix.entities.LocationSectionSubdivision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LocationSectionSubdivisionRepository extends JpaRepository<LocationSectionSubdivision, Long> {
    Optional<LocationSectionSubdivision> getLocationSectionSubdivisionById(Long id);
}