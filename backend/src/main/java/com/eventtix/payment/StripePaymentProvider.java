package com.eventtix.payment;

import com.eventtix.order.entities.Order;
import com.eventtix.payment.dtos.PaymentEvent;
import com.eventtix.payment.dtos.PaymentLineItemData;
import com.eventtix.payment.dtos.PaymentSessionResult;
import com.eventtix.payment.exceptions.InvalidWebhookSignatureException;
import com.eventtix.payment.exceptions.PaymentProviderException;
import com.eventtix.payment.exceptions.WebhookDeserializationException;
import com.stripe.StripeClient;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// This bean exists only when Stripe is configured
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.stripe", name = "secret-key")
public class StripePaymentProvider implements PaymentProvider {
    private final PaymentProperties paymentProperties;

    @Value("${spring.frontend.url}")
    private String frontendUrl;
    @Value(("${spring.stripe.signature-header}"))
    private String signatureHeader;
    @Value(("${spring.stripe.webhook-secret}"))
    private String webhookSecret;
    @Value(("${spring.stripe.secret-key}"))
    private String secretKey;

    private StripeClient stripeClient;

    @PostConstruct
    public void init() {
        this.stripeClient = new StripeClient(secretKey);
    }


    @Override
    public PaymentProviderType getType() {
        return PaymentProviderType.STRIPE;
    }

    @Override
    public PaymentSessionResult createCheckoutSession(Order order, List<PaymentLineItemData> paymentLineItemData, String customerEmail, Instant expiresAt) {
        var orderId = order.getId().toString();

        var params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setClientReferenceId(orderId)
                .setCustomerEmail(customerEmail)
                .setExpiresAt(expiresAt.getEpochSecond())
                .putMetadata("orderId", orderId)
                .putMetadata("userOrderNumber", order.getUserOrderNumber())
                // Copied the order data to PaymentIntent, which makes finding the order in Strip easier in case of
                // managing the refunds or customer support.
                .setPaymentIntentData(SessionCreateParams.PaymentIntentData.builder()
                        .putMetadata("orderId", orderId)
                        .putMetadata("userOrderNumber", order.getUserOrderNumber())
                        .build())
                .setSuccessUrl(frontendUrl + paymentProperties.getSuccessUrlEndpoint())
                .setCancelUrl(frontendUrl + "/cart");

        for (var item : paymentLineItemData) {
            params.addLineItem(SessionCreateParams.LineItem.builder()
                    .setQuantity(item.quantity())
                    .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                            .setCurrency(paymentProperties.getCurrency())
                            .setUnitAmount(toMinorUnits(item.unitPrice()))
                            .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                    .setName(item.productName())
                                    .build())
                            .build())
                    .build()
            );
        }

        // The idempotency key protects against creating two sessions for the same order in case of a network error or retry.
        var options = RequestOptions.builder()
                .setIdempotencyKey("checkout-order-" + orderId)
                .build();
        try {
            var session = stripeClient.v1().checkout().sessions().create(params.build(), options);
            return new PaymentSessionResult(session.getId(), session.getUrl());
        } catch (StripeException e) {
            log.error("Could not create a Stripe Checkout session for order {}", orderId, e);
            throw new PaymentProviderException();
        }
    }

    @Override
    public PaymentSessionStatus expireSession(String sessionId) {
        try {
            var session = stripeClient.v1().checkout().sessions().retrieve(sessionId);
            if ("open".equals(session.getStatus())) {
                session = stripeClient.v1().checkout().sessions().expire(sessionId);
            }
            return toSessionStatus(session.getStatus());
        } catch (StripeException e) {
            log.error("Could not expire the Stripe Checkout sesssion {}", sessionId, e);
            throw new PaymentProviderException();
        }
    }

    @Override
    public Optional<PaymentEvent> parseWebhook(String payload, Map<String, String> headers) throws InvalidWebhookSignatureException {
        String signature = headers.get(signatureHeader);
        if (signature == null) {
            throw new InvalidWebhookSignatureException();
        }

        com.stripe.model.Event event;
        try {
            event = Webhook.constructEvent(payload, signature, webhookSecret);
        } catch (SignatureVerificationException e) {
            log.warn("Rejected a Stripe webhook request due to invalid signature: {}", e.getMessage());
            throw new InvalidWebhookSignatureException();
        }
        log.info("Received a Stripe webhook event: {}", event.getType());

        return switch (event.getType()) {
            case "checkout.session.completed", "checkout.session.async_payment_succeeded" -> {
                var session = (Session) deserialize(event);
                if ("paid".equals(session.getPaymentStatus())) {
                    log.info("Processing a paid Stripe Checkout session: {} ({})", session.getId(), event.getType());
                    yield Optional.of(new PaymentEvent(
                            PaymentEventType.PAID,
                            session.getId()
                    ));
                }
                log.info("Stripe Checkout session {} is not paid yet, ignoring the event {}", session.getId(), event.getType());
                yield Optional.empty();
            }
            case "checkout.session.async_payment_failed" -> {
                var session = (Session) deserialize(event);
                log.info("Delayed payment failed for Stripe Checkout session: {}", session.getId());
                yield Optional.of(new PaymentEvent(
                        PaymentEventType.FAILED,
                        session.getId()));
            }
            case "checkout.session.expired" -> {
                var session = (Session) deserialize(event);
                log.info("Processing an expired Stripe Checkout session: {}", session.getId());
                yield Optional.of(new PaymentEvent(
                        PaymentEventType.EXPIRED,
                        session.getId()));
            }
            default -> {
                log.debug("Ingoring the Stripe event {}", event.getType());
                yield Optional.empty();
            }
        };
    }

    @Override
    public Optional<PaymentEventType> getSessionOutcome(String sessionId) {
        try {
            var session = stripeClient.v1().checkout().sessions().retrieve(sessionId);
            if ("paid".equals(session.getPaymentStatus())) {
                return Optional.of(PaymentEventType.PAID);
            } else if ("expired".equals(session.getStatus())) {
                return Optional.of(PaymentEventType.EXPIRED);
            } else {
                return Optional.empty();
            }
        } catch (StripeException e) {
            log.error("Could not retrieve the Stripe Checkout sesssion {}", sessionId, e);
            throw new PaymentProviderException();
        }
    }

    private static PaymentSessionStatus toSessionStatus(String stripeStatus) {
        return switch (stripeStatus) {
            case "open" -> PaymentSessionStatus.OPEN;
            case "complete" -> PaymentSessionStatus.COMPLETE;
            case "expired" -> PaymentSessionStatus.EXPIRED;
            default -> throw new IllegalArgumentException("Unknown Stripe session status: " + stripeStatus);
        };
    }

    private static StripeObject deserialize(com.stripe.model.Event event) {
        var deserializer = event.getDataObjectDeserializer();
        return deserializer.getObject().orElseGet(() -> {
            // Most likely the API version used to send the webhook is different from the one used to deserialize it.
            try {
                return deserializer.deserializeUnsafe();
            } catch (EventDataObjectDeserializationException e) {
                throw new WebhookDeserializationException("Failed to deserialize Stripe event " + event.getId() + ": " + e.getMessage());
            }
        });
    }

    // Fine only for 2-decimal currencies only.
    private static long toMinorUnits(BigDecimal amount) {
        return amount.movePointRight(2).longValueExact();
    }
}
