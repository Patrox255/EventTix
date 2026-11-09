package com.eventtix.order;

import com.eventtix.order.entities.OrderStatus;
import com.eventtix.order.entities.OrderStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderStatusRepository extends JpaRepository<OrderStatus, Long> {
    Optional<OrderStatus> findByStatus(OrderStatusEnum orderStatusEnum);
}