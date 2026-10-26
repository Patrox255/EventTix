package com.eventtix.location.dtos;

import com.eventtix.locationSectionSubdivision.dtos.LocationListSubdivsionInfoDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class LocationWithAuthInfoAndSubdivisionsInfoDto extends LocationBaseDto {
    private Boolean isLocationManager = false;
    private List<LocationListSubdivsionInfoDto> subdivisionsInfo = new ArrayList<>();
}
