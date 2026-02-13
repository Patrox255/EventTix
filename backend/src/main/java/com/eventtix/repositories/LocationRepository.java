package com.eventtix.repositories;

import com.eventtix.dtos.location.LocationDto;
import com.eventtix.entities.Location;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LocationRepository extends JpaRepository<Location, UUID> {
    @Query(value = "SELECT * FROM location WHERE ST_DWithin(coords, :point, :distance)", nativeQuery = true)
    public Optional<Location> findLocationWithinSpecificDistanceFromPoint(
            @Param("point") Point point, @Param("distance") Double distanceInMeters);

    Optional<Location> findLocationById(UUID id);

    @Query("SELECT l FROM Location l")
    Page<Location> findLocations(Pageable pageable);
}