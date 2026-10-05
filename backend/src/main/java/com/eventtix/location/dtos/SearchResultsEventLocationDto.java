package com.eventtix.location.dtos;

import lombok.Data;

import java.util.UUID;

@Data
public class SearchResultsEventLocationDto {
    private UUID id;
    private String name;
    private String city;
    private String address;
    private String postalCode;
    private Double latitude;
    private Double longitude;
    private Double distanceInKm;
}
