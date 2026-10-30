package com.eventtix.event.dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CreateEventSectionRequest {
    private Long standingSectionId;
    private Long seatedSectionId;

    // Here both standing sections and seated sections require a price and discount, therefore these fields are required.
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price cannot be negative")
    private BigDecimal price;
    @DecimalMin(value = "0.0", inclusive = true, message = "Discount cannot be negative")
    @DecimalMax(value = "1", inclusive = true, message = "Discount cannot be greater than 1")
    private BigDecimal discount = BigDecimal.ZERO;
    // In case a null is provided then the value from the related section would be used.
    @Min(value = 1, message = "Max tickets number must be at least 1")
    private Integer maxTicketsNumber;
    private Boolean active = true;

    private UUID eventId;
}
