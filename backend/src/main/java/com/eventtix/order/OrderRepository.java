package com.eventtix.order;

import com.eventtix.order.entities.Order;
import com.eventtix.order.entities.OrderStatusEnum;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID>, JpaSpecificationExecutor<Order> {
    @Query("""
                SELECT CASE WHEN COUNT(o) > 0 THEN true ELSE false END
                    FROM Order o
                    WHERE o.userOrderNumber = :orderNumber AND o.user.id = :userId
            """)
    public boolean existsByOrderNumberAndUserId(String orderNumber, int userId);

    @Query("""
                SELECT o FROM Order o
                WHERE o.user.id = :userId AND o.status.status = :status
            """)
    public Optional<Order> findByUserIdAndStatus(int userId, OrderStatusEnum status);

    @Query("""
                SELECT o FROM Order o
                WHERE o.user.id = :userId AND o.status.status = :status
            """)
    public List<Order> findMultipleByUserIdAndStatus(int userId, OrderStatusEnum status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.paymentSessionId = :paymentSessionId")
    public Optional<Order> findByPaymentSessionIdForUpdate(String paymentSessionId);

    @Query("""
                SELECT o.id FROM Order o
                WHERE o.status.status = :status AND o.expiresAt < :threshold
            """)
    List<UUID> findIdsByStatusAndExpiresAtBefore(OrderStatusEnum status, Instant threshold);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.id = :id")
    Optional<Order> findByIdForUpdate(UUID id);

    @EntityGraph(attributePaths = {"status"})
    @Query("""
                SELECT o FROM Order o
                WHERE o.paymentSessionId = :paymentSessionId
            """)
    public Optional<Order> findByPaymentSessionId(String paymentSessionId);

    @EntityGraph(attributePaths = {
            "tickets.event",
            "tickets.event.eventInformation",
            "tickets",
            "tickets.seat",
            "tickets.standingSection",
    })
    @Query("""
                SELECT o FROM Order o
                WHERE o.id = :id
                AND o.user.id = :userId
            """)
    public Optional<Order> findByIdAndUserId(UUID id, int userId);
}