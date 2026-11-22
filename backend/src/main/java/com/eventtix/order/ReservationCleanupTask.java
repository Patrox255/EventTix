package com.eventtix.order;

import com.eventtix.order.entities.OrderStatusEnum;
import com.eventtix.ticket.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
@Slf4j
@RequiredArgsConstructor
public class ReservationCleanupTask {
    // The payment provider sends the webhook related to expiration right after the session expires, therefore this task
    // only takes over when the webhook had a full minute and still hasn't arrived.
    private static final Duration ORDER_EXPIRY_GRACE = Duration.ofMinutes(1);

    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final TicketService ticketService;

    @Scheduled(fixedDelayString = "${spring.reservations.cleanup-interval:PT1M}")
    public void cleanup() {
        expireUnpaidOrders();
        releasedExpiredReservations();
    }

    private void expireUnpaidOrders() {
        var threshold = Instant.now().minus(ORDER_EXPIRY_GRACE);
        var expiredOrderIds = orderRepository.findIdsByStatusAndExpiresAtBefore(OrderStatusEnum.PENDING, threshold);
        for (var orderId : expiredOrderIds) {
            try {
                orderService.expireOrderIfUnpaid(orderId);
            } catch (Exception e) {
                log.error("Could not expire order {}", orderId, e);
            }
        }
        if (!expiredOrderIds.isEmpty()) {
            log.info("Expired {} unpaid orders", expiredOrderIds.size());
        }
    }

    private void releasedExpiredReservations() {
        var released = ticketService.releaseExpiredReservations();
        if (released > 0) {
            log.info("Released {} expired ticket reservations", released);
        }
    }
}