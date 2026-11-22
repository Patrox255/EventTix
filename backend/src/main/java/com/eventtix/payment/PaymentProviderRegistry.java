package com.eventtix.payment;

import com.eventtix.payment.exceptions.UnknownPaymentProviderException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Holds all configured providers. New sessions are always created with the active one (spring.payment.provider),
 * though webhooks and expiring of old sessions can address any provider.
 */
@Component
public class PaymentProviderRegistry {
    private final Map<PaymentProviderType, PaymentProvider> providers;
    private final PaymentProviderType activeType;
    private final PaymentProperties paymentProperties;

    public PaymentProviderRegistry(List<PaymentProvider> providers, PaymentProperties paymentProperties) {
        var activeProvider = paymentProperties.getProvider();
        this.providers = providers.stream()
                .collect(Collectors.toMap(PaymentProvider::getType, Function.identity()));
        this.activeType = PaymentProviderType.fromString(activeProvider);
        if (!this.providers.containsKey(activeType)) {
            throw new IllegalStateException("Active payment provider " + activeProvider + " is not configured");
        }
        this.paymentProperties = paymentProperties;
    }

    public PaymentProvider getActive() {
        return providers.get(activeType);
    }

    public PaymentProvider get(PaymentProviderType type) {
        var provider = type == null ? null : providers.get(type);
        if (provider == null) {
            throw new UnknownPaymentProviderException(String.valueOf(type));
        }
        return provider;
    }
}
