package com.eventtix.location;

import com.eventtix.location.entities.Location;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface LocationRepository extends JpaRepository<Location, UUID>, JpaSpecificationExecutor<Location> {
    @Query(value = "SELECT * FROM location WHERE ST_DWithin(coords, :point, :distance)", nativeQuery = true)
    public Optional<Location> findLocationWithinSpecificDistanceFromPoint(
            @Param("point") Point point, @Param("distance") Double distanceInMeters);

    @EntityGraph(attributePaths = {"locationSectionSubdivisions", "locationManagers.user"})
    Optional<Location> findLocationById(UUID id);

    @EntityGraph(attributePaths = {"locationManagers.user"})
    Optional<Location> findLocationWithManagersById(UUID id);

    @EntityGraph(attributePaths = "locationSectionSubdivisions")
    Page<Location> findAll(Specification<Location> spec, Pageable pageable);

    Optional<Location> findByName(String name);
}