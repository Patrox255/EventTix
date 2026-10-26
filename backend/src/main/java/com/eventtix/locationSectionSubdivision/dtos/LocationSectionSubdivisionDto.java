package com.eventtix.locationSectionSubdivision.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.LinkedHashSet;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
public class LocationSectionSubdivisionDto extends LocationSectionSubdivisionGeneralInfoDto {
    private Set<SeatedSectionDto> seatedSections = new LinkedHashSet<>();
    private Set<StandingSectionDto> standingSections = new LinkedHashSet<>();
}