package com.eventtix.locationSectionSubdivision;

import com.eventtix.locationSectionSubdivision.entities.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatRepository extends JpaRepository<Seat, Long> {

}