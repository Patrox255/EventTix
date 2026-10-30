package com.eventtix.event;

import com.eventtix.event.entities.EventStatus;
import com.eventtix.event.entities.EventStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EventStatusRepository extends JpaRepository<EventStatus, Integer> {
    Optional<EventStatus> findByName(EventStatusEnum eventStatusEnum);
}