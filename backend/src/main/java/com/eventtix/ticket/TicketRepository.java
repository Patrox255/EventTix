package com.eventtix.ticket;

import com.eventtix.ticket.entities.Ticket;
import com.eventtix.ticket.entities.TicketStatus;
import com.eventtix.ticket.entities.TicketStatusEnum;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {
    @Query("""
                SELECT COUNT(t) FROM Ticket t
                WHERE t.event.id = :eventId AND 
                (
                    t.ticketStatus.name = :paidStatus 
                    OR (t.ticketStatus.name = :notPaidStatus AND t.reservedUntil is not null AND t.reservedUntil > :currentTime)
                )
            """)
    int countReservedTicketsByEventId(UUID eventId, TicketStatusEnum paidStatus, TicketStatusEnum notPaidStatus, Instant currentTime);

    public record EventStandingSectionReservedTicketsStats(
            long paidTicketsCount,
            long reservedNotPaidTicketsCount
    ) {
    }

    @Query("""
                SELECT 
                (
                    SELECT COUNT(*) FROM Ticket t
                    WHERE t.event.id = :eventId AND t.standingSection.id = :standingSectionId AND t.ticketStatus.name = :paidStatus            
                ) as paidTicketsCount,
                (
                    SELECT COUNT(*) FROM Ticket t
                    WHERE t.event.id = :eventId AND t.standingSection.id = :standingSectionId 
                        AND (t.ticketStatus.name = :notPaidStatus AND t.reservedUntil is not null AND t.reservedUntil > :currentTime)
                ) as reservedTicketsCount
            """)
    EventStandingSectionReservedTicketsStats getEventStandingSectionReservedTicketsStats(UUID eventId, long standingSectionId,
                                                                                         TicketStatusEnum paidStatus, TicketStatusEnum notPaidStatus, Instant currentTime);

    @Query("""
                SELECT t FROM Ticket t
                WHERE t.user.id = :userId AND t.ticketStatus.name = :ticketStatus
            """)
    List<Ticket> findByUserIdAndTicketStatus_Name(int userId, TicketStatusEnum ticketStatus);

    @Query("""
                SELECT t FROM Ticket t
                WHERE t.user.id = :userId AND t.ticketStatus.name = :ticketStatus
                ORDER BY t.createdAt DESC
            """)
    @EntityGraph(attributePaths = {
            "seat",
            "seat.seatedSection",
            "standingSection",
            "event",
            "event.location",
            "event.eventStatus",
            "event.eventInformation",
            "event.eventInformation.organizer",
            "ticketStatus"
    })
    List<Ticket> findByUserIdAndTicketStatus_Name_ForTicketDto(int userId, TicketStatusEnum ticketStatus);

    @Query("""
                SELECT t FROM Ticket t
                WHERE t.user.id = :userId AND t.ticketStatus.name = :notPaidTicketStatus
                AND t.order IS NULL AND t.reservedUntil IS NOT NULL AND t.reservedUntil > :now
            """)
    List<Ticket> findUserActiveReservedTicketsWithoutOrder(int userId, TicketStatusEnum notPaidTicketStatus, Instant now);

    @Query("""
                SELECT t.ticketStatus.name FROM Ticket t
                WHERE t.event.id = :eventId AND t.seat.id = :seatId AND 
                (
                    t.ticketStatus.name = :paidStatus 
                    OR (t.ticketStatus.name = :notPaidStatus AND t.reservedUntil is not null AND t.reservedUntil > :currentTime)
                )       
            """)
    List<TicketStatusEnum> findBlockingTicketStatusesForSeat(UUID eventId, long seatId, TicketStatusEnum paidStatus,
                                                             TicketStatusEnum notPaidStatus, Instant currentTime);

    @Query("""
                SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END FROM Ticket t
                WHERE t.event.id = :eventId AND t.seat.id = :seatId AND t.user.id = :userId
                AND t.ticketStatus.name = :inCartStatus
            """)
    boolean hasUserATicketForSeatInTheCart(UUID eventId, long seatId, int userId, TicketStatusEnum inCartStatus);

    @Modifying
    @Query("""
                DELETE FROM Ticket t
                WHERE t.id = :ticketId AND t.user.id = :userId AND t.ticketStatus.name = :ticketStatus
            """)
    int deleteByIdAndUserIdAndTicketStatus_Name(UUID ticketId, int userId, TicketStatusEnum ticketStatus);

    @Modifying
    @Query("""
                DELETE FROM Ticket t
                WHERE t.ticketStatus = :notPaidStatus
                AND t.reservedUntil IS NOT NULL AND t.reservedUntil < :now
                AND t.order IS NULL
            """)
    int deleteExpiredReservations(TicketStatus notPaidStatus, Instant now);
}