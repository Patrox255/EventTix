package com.eventtix.payment;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConfigurationProperties(prefix = "spring.payment")
@Getter
@Setter
public class PaymentProperties {
    private String provider;
    private String successUrlEndpoint;
    private String currency;
    // The initial hold of the tickets which is used when the user proceeds from the cart (TicketService.startReservationOfUserCart),
    // then the user has x minutes to complete the checkout (currently to choose order billing details).
    private Duration orderAndTicketReservationDuration;
    // Stripe checkout sessions have to live for at least 30 minutes, so at the checkout the reservation is extended to cover
    // the whole payment window.
    private Duration paymentSessionDuration;
    // The tickets are even held a bit longer than the session, so a payment finished in the last second can still be
    // confirmed by the webhook.
    private Duration paymentReservationBufferDuration;
}
