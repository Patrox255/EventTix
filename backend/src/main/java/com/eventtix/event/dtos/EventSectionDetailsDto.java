package com.eventtix.event.dtos;

import com.eventtix.locationSectionSubdivision.dtos.SeatedSectionDto;
import com.eventtix.locationSectionSubdivision.dtos.StandingSectionDto;
import jakarta.annotation.Nullable;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class EventSectionDetailsDto {
    private UUID id;
    @Nullable
    private SeatedSectionDto seatedSection;
    @Nullable
    private StandingSectionDto standingSection;
    private BigDecimal price;
    private BigDecimal discount;
    private BigDecimal effectivePrice;
    private Boolean active;
    private Integer maxTicketsNumber;
}
