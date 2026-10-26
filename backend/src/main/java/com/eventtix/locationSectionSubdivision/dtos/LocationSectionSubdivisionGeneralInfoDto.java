package com.eventtix.locationSectionSubdivision.dtos;

import lombok.Data;

@Data
public class LocationSectionSubdivisionGeneralInfoDto {
    private Long id;
    private String name;
    private Boolean active = true;
    private Integer maxCapacity = 0;
    private GridDefinitionDto gridDefinition;
}
