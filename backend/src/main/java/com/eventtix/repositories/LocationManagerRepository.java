package com.eventtix.repositories;

import com.eventtix.entities.LocationManager;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationManagerRepository extends JpaRepository<LocationManager, Integer> {
}