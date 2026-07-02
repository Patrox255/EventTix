package com.eventtix.location.dtos;

import com.eventtix.locationSectionSubdivision.dtos.LocationListSubdivsionInfoDto;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class LocationDto {
    private UUID id;
    private String name;
    private String city;
    private String address;
    private String postalCode;
    private Double latitude;
    private Double longitude;
    private Integer maxCapacity;
    private List<LocationListSubdivsionInfoDto> subdivisionsInfo = new ArrayList<>();
    private List<UUID> relatedEventsIds = new ArrayList<>();
}
