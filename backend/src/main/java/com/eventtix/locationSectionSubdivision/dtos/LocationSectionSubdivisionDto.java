package com.eventtix.locationSectionSubdivision.dtos;

import com.eventtix.locationSectionSubdivision.entities.GridDefinition;
import lombok.*;

import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class LocationSectionSubdivisionDto implements Serializable {
    private Long id;
    private String name;
    private Boolean active = true;
    private GridDefinition gridDefinition;
    private Integer maxCapacity = 0;
    private Set<SeatedSectionDto> seatedSections = new LinkedHashSet<>();
    private Set<StandingSectionDto> standingSections = new LinkedHashSet<>();
}