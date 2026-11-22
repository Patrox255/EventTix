package com.eventtix.payment;

import com.eventtix.payment.dtos.PaymentEvent;
import com.eventtix.payment.exceptions.InvalidWebhookSignatureException;
import com.stripe.net.Webhook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class StripePaymentProviderWebhookTest {
    private static final String SECRET = "whsec_test_secret";
    private static final String HEADER = "Stripe-Signature";

    private StripePaymentProvider provider;

    @BeforeEach
    void setUp() {
        provider = new StripePaymentProvider(mock(PaymentProperties.class));
        ReflectionTestUtils.setField(provider, "signatureHeader", HEADER);
        ReflectionTestUtils.setField(provider, "webhookSecret", SECRET);
    }

    private static String payload(String eventType, String paymentStatus) {
        return """
                {"id":"evt_test_1","object":"event","api_version":"2020-08-27","created":1700000000,"livemode":false,
                 "type":"%s",
                 "data":{"object":{"id":"cs_test_1","object":"checkout.session",
                          "status":"complete","payment_status":"%s"}}}
                """.formatted(eventType, paymentStatus);
    }

    private Optional<PaymentEvent> parse(String eventType, String paymentStatus) throws Exception {
        var body = payload(eventType, paymentStatus);
        var timestamp = Instant.now().getEpochSecond();
        var signature = Webhook.Util.computeHmacSha256(SECRET, timestamp + "." + body);
        return provider.parseWebhook(body, Map.of(HEADER, "t=" + timestamp + ",v1=" + signature));
    }

    @Test
    void shouldMapPaidCompletedSessionToPaid() throws Exception {
        assertThat(parse("checkout.session.completed", "paid"))
                .contains(new PaymentEvent(PaymentEventType.PAID, "cs_test_1"));
    }

    @Test
    void shouldIgnoreCompletedSessionThatIsNotPaidYet() throws Exception {
        // delayed payment methods - the money is confirmed later by async_payment_succeeded
        assertThat(parse("checkout.session.completed", "unpaid")).isEmpty();
    }

    @Test
    void shouldMapAsyncPaymentSucceededToPaid() throws Exception {
        assertThat(parse("checkout.session.async_payment_succeeded", "paid"))
                .contains(new PaymentEvent(PaymentEventType.PAID, "cs_test_1"));
    }

    @Test
    void shouldNotTreatAsyncPaymentSucceededAsPaidWhenSessionIsStillUnpaid() throws Exception {
        assertThat(parse("checkout.session.async_payment_succeeded", "unpaid")).isEmpty();
    }

    @Test
    void shouldMapAsyncPaymentFailedToFailed() throws Exception {
        assertThat(parse("checkout.session.async_payment_failed", "unpaid"))
                .contains(new PaymentEvent(PaymentEventType.FAILED, "cs_test_1"));
    }

    @Test
    void shouldMapExpiredSessionToExpired() throws Exception {
        assertThat(parse("checkout.session.expired", "unpaid"))
                .contains(new PaymentEvent(PaymentEventType.EXPIRED, "cs_test_1"));
    }

    @Test
    void shouldIgnoreEventsTheApplicationDoesNotCareAbout() throws Exception {
        assertThat(parse("charge.failed", "unpaid")).isEmpty();
        assertThat(parse("payment_intent.payment_failed", "unpaid")).isEmpty();
    }

    @Test
    void shouldRejectInvalidSignature() {
        var body = payload("checkout.session.completed", "paid");

        assertThatThrownBy(() -> provider.parseWebhook(body,
                Map.of(HEADER, "t=" + Instant.now().getEpochSecond() + ",v1=deadbeef")))
                .isInstanceOf(InvalidWebhookSignatureException.class);
    }

    @Test
    void shouldRejectMissingSignatureHeader() {
        assertThatThrownBy(() -> provider.parseWebhook(payload("checkout.session.completed", "paid"), Map.of()))
                .isInstanceOf(InvalidWebhookSignatureException.class);
    }
}