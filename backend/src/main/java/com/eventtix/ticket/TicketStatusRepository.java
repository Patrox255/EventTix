package com.eventtix.ticket;

import com.eventtix.ticket.entities.TicketStatus;
import com.eventtix.ticket.entities.TicketStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TicketStatusRepository extends JpaRepository<TicketStatus, Integer> {
    @Query("select ts from TicketStatus ts where ts.name = :ticketStatus")
    Optional<TicketStatus> findByName(TicketStatusEnum ticketStatus);
}