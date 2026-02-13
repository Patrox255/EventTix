package com.eventtix.dtos.location;

import lombok.Data;

@Data
public class GetLocationsRequest {
    private Integer page = null;
    private Integer size = null;
}
