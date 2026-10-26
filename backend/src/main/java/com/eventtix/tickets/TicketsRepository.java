package com.eventtix.tickets;

import com.eventtix.event.entities.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface TicketsRepository extends JpaRepository<Ticket, UUID> {
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.event.id = :eventId AND t.status IN ('NOT_PAID', 'PAID')")
    public int countReservedTicketsByEventId(UUID eventId);
}
