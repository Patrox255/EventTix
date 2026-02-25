package com.eventtix.repositories;

import com.eventtix.dtos.location.SeatedSectionDto;
import com.eventtix.entities.LocationSectionSubdivision;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LocationSectionSubdivisionRepository extends JpaRepository<LocationSectionSubdivision, Long> {
    Optional<LocationSectionSubdivision> getLocationSectionSubdivisionById(Long id);

    @EntityGraph(attributePaths = {"standingSections", "seatedSections"})
    @Query("select lss from LocationSectionSubdivision lss where lss.id = :id")
    Optional<LocationSectionSubdivision> getLocationSectionSubdivisionByIdWithNestedSectionsData(@Param("id") Long id);
}