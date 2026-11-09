package com.eventtix.payment;

import com.eventtix.order.OrderService;
import com.eventtix.payment.exceptions.WebhookDeserializationException;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.TreeMap;

@Slf4j
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentWebhookController {
    private final OrderService orderService;
    private final PaymentProviderRegistry paymentProviderRegistry;

    // Every provider has its own webhook endpoint.
    @PostMapping("/webhook/{provider}")
    public ResponseEntity<Void> handleWebhook(@PathVariable("provider") String provider,
                                              @RequestBody String payload,
                                              @RequestHeader Map<String, String> headers) {
        var paymentProvider = paymentProviderRegistry.get(PaymentProviderType.fromString(provider));
        // Just in case we store the headers in a case-insensitive map.
        Map<String, String> caseInsensitiveHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        caseInsensitiveHeaders.putAll(headers);

        paymentProvider.parseWebhook(payload, caseInsensitiveHeaders).ifPresent(event -> {
            switch (event.getType()) {
                case PAID -> orderService.markOrderAsPaid(event.getSessionId());
                case EXPIRED -> orderService.markOrderAsExpired(event.getSessionId());
            }
        });
        return ResponseEntity.ok().build();
    }
}
