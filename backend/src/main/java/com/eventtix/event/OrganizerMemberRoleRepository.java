package com.eventtix.event;

import com.eventtix.event.entities.OrganizerMemberRole;
import com.eventtix.event.entities.OrganizerMemberRoleEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrganizerMemberRoleRepository extends JpaRepository<OrganizerMemberRole, Integer> {
    Optional<OrganizerMemberRole> findByName(OrganizerMemberRoleEnum organizerMemberRoleEnum);
}