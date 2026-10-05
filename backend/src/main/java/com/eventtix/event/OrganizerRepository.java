package com.eventtix.event;

import com.eventtix.event.entities.Organizer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface OrganizerRepository extends JpaRepository<Organizer, UUID> {
    @Query("SELECT CASE WHEN COUNT(o) > 0 THEN true ELSE false END FROM Organizer o JOIN o.organizerMembers m WHERE o.id = :organizerId AND m.user.id = :userId")    public boolean isUserIdOneOfTheOrganizerMembers(UUID organizerId, Integer userId);
}