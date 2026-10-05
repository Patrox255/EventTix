package com.eventtix.locationSectionSubdivision;

import com.eventtix.locationSectionSubdivision.entities.StandingSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StandingSectionRepository extends JpaRepository<StandingSection, Long> {
    @Query("select ss from StandingSection ss where ss.id in :ids and ss.locationSectionSubdivision.id = :locationSectionSubdivisionId")
    public List<StandingSection> findAllByIdAndLocationSectionSubdivisionId(List<Long> ids, Long locationSectionSubdivisionId);
}