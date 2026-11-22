package com.eventtix.payment;

import com.eventtix.order.OrderRepository;
import com.eventtix.order.OrderService;
import com.eventtix.order.entities.OrderStatusEnum;
import com.eventtix.user.auth.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
/**
 * Reconciles the state of orders after checkout, in case a webhook was missed or ignored.
 */
public class OrderPaymentReconciler {
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final PaymentProviderRegistry paymentProviderRegistry;
    private final AuthService authService;

    public void reconcileAfterCheckout(String sessionId) {
        try {
            var order = orderRepository.findByPaymentSessionId(sessionId).orElse(null);
            if (order == null || order.getStatus().getStatus() != OrderStatusEnum.PENDING) {
                return;
            }
            // Only the owner can trigger a call to the provider
            if (!order.getUser().getId().equals(authService.getAuthUserDetails().getId())) {
                return;
            }
            var outcome = paymentProviderRegistry.get(order.getPaymentProvider()).getSessionOutcome(sessionId).orElse(null);
            if (outcome == PaymentEventType.PAID) {
                log.warn("Order {} is paid in {}, but no webhook confirmed it - reconciling the state by marking the order as paid", order.getId(), order.getPaymentProvider());
                orderService.markOrderAsPaid(sessionId);
            }
        } catch (RuntimeException e) {
            log.warn("Could not reconcile the order for the session {}", sessionId, e);
        }
    }
}
