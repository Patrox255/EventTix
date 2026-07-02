package com.eventtix.location;

import com.eventtix.location.entities.LocationManager;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationManagerRepository extends JpaRepository<LocationManager, Integer> {
}
