package com.eventtix.locationSectionSubdivision;

import com.eventtix.locationSectionSubdivision.dtos.SeatedSectionDto;
import com.eventtix.locationSectionSubdivision.entities.SeatedSection;
import jakarta.persistence.Entity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SeatedSectionRepository extends JpaRepository<SeatedSection, Long> {
    Optional<SeatedSection> getSeatedSectionById(Long id);
    @EntityGraph(attributePaths = "seats")
    @Query("select ss from SeatedSection ss where ss.id = :id")
    Optional<SeatedSection> getSeatedSectionByIdWithSeatsData(@Param("id") Long id);
    @Query("""
            select new com.eventtix.locationSectionSubdivision.dtos.SeatedSectionDto( 
                ss.id, ss.name, ss.color, ss.active, ss.gridDefinition, (select COUNT(s) from ss.seats s), ss.gridCells) 
             from SeatedSection ss where ss.locationSectionSubdivision.id = :locationSectionSubdivisionId
    """)
    List<SeatedSectionDto> getSeatedSectionsDtosBasedOnRelatedSubdivisionId(Long locationSectionSubdivisionId);
    @EntityGraph(attributePaths = "seats")
    @Query("select ss from SeatedSection ss where ss.locationSectionSubdivision.id = :locationSectionSubdivisionId and ss.id in :ids")
    List<SeatedSection> findAllByIdAndLocationSectionSubdivisionId(List<Long> ids, Long locationSectionSubdivisionId);
}