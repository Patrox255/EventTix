package com.eventtix.services;

import com.eventtix.dtos.PageableResponse;
import com.eventtix.dtos.location.CreateLocationRequest;
import com.eventtix.dtos.location.CreateLocationSectionSubdivisionRequest;
import com.eventtix.dtos.location.GetLocationsRequest;
import com.eventtix.dtos.location.LocationDto;
import com.eventtix.entities.Location;
import com.eventtix.entities.LocationManager;
import com.eventtix.entities.LocationSectionSubdivision;
import com.eventtix.exceptions.location.LocationNotFoundException;
import com.eventtix.exceptions.location.SimilarLocationHasAlreadyBeenCreatedException;
import com.eventtix.mappers.location.LocationMapper;
import com.eventtix.repositories.LocationManagerRepository;
import com.eventtix.repositories.LocationRepository;
import com.eventtix.services.user.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LocationService {
    private final LocationRepository locationRepository;
    private final GeometryService geometryService;
    private final LocationMapper locationMapper;
    private final LocationManagerRepository locationManagerRepository;
    private final AuthService authService;

    @Value("${spring.geometry.overlappingLocationsDistance}")
    private Double overlappingLocationsDistance;

    @Transactional
    public LocationDto createLocation(CreateLocationRequest createLocationRequest) {
        Point locationPoint = geometryService.createPoint(createLocationRequest.getLongitude().doubleValue(), createLocationRequest.getLatitude().doubleValue());
        var overlappingLocation = locationRepository.findLocationWithinSpecificDistanceFromPoint(locationPoint, overlappingLocationsDistance);
        if (overlappingLocation.isPresent()) {
            throw new SimilarLocationHasAlreadyBeenCreatedException();
        }

        var locationEntity = locationMapper.toEntity(createLocationRequest);
        locationEntity.setLocation(locationPoint);

        LocationManager locationManagerEntry = LocationManager.builder()
                        .user(authService.getCurrentUser())
                        .location(locationEntity)
                        .build();
        locationManagerRepository.save(locationManagerEntry);
        return locationMapper.toDto(locationEntity);
    }

    public LocationDto getLocationById(UUID id) {
        var locationEntity = locationRepository.findById(id).orElseThrow(() -> new LocationNotFoundException());
        return locationMapper.toDto(locationEntity);
    }

    public PageableResponse<LocationDto> getAllLocations(Pageable pageable) {
        PageRequest pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        var locationsPage = locationRepository.findLocations(pageRequest);
        return new PageableResponse<LocationDto>(locationsPage.getTotalPages(), locationsPage.getTotalElements(), locationsPage.getContent()
                .stream()
                .map(locationMapper::toDto)
                .toList());
    }
}
