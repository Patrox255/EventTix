package com.eventtix.payment;

import com.eventtix.order.entities.Order;
import com.eventtix.payment.dtos.PaymentEvent;
import com.eventtix.payment.dtos.PaymentLineItemData;
import com.eventtix.payment.dtos.PaymentSessionResult;
import com.eventtix.payment.exceptions.InvalidWebhookSignatureException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Contract of a payment system. OrderService and the webhook controller will only know this interface.
 */
public interface PaymentProvider {
    PaymentProviderType getType();

    /**
     * Creates a hosted payment page for the order
     *
     * @param expiresAt when the page stops accepting payments
     */
    PaymentSessionResult createCheckoutSession(Order order, List<PaymentLineItemData> paymentLineItemData, String customerEmail,
                                               Instant expiresAt);

    /**
     * Closes the session if it is still open, therefore it can no longer be paid.
     *
     * @return the status after the attempt - COMPLETE means the user has already paid and nothing has been closed.
     */
    PaymentSessionStatus expireSession(String sessionId);

    /**
     * Verifies the authenticity of the webhook data and parses it into a PaymentEvent.
     *
     * @return empty for events the provider does not care about, otherwise the parsed event
     * @throws InvalidWebhookSignatureException when the request was not sent by the provider
     */
    Optional<PaymentEvent> parseWebhook(String payload, Map<String, String> headers) throws InvalidWebhookSignatureException;

    /**
     * Asks the provider directly about the final outcome of the session. Used to reconcile the state when a webhook was
     * missed or ignored.
     *
     * @return PAID or EXPIRED when the outcome is final, empty when the session is still open or the payment is processing
     */
    Optional<PaymentEventType> getSessionOutcome(String sessionId);
}
