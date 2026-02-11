package com.eventtix.services;

import com.eventtix.dtos.location.CreateLocationRequest;
import com.eventtix.dtos.location.LocationDto;
import com.eventtix.entities.LocationManager;
import com.eventtix.entities.LocationSectionSubdivision;
import com.eventtix.exceptions.LocationNotFoundException;
import com.eventtix.exceptions.SimilarLocationHasAlreadyBeenCreatedException;
import com.eventtix.mappers.LocationMapper;
import com.eventtix.repositories.LocationManagerRepository;
import com.eventtix.repositories.LocationRepository;
import com.eventtix.services.user.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LocationService {
    private final LocationRepository locationRepository;
    private final GeometryService geometryService;
    private final LocationMapper locationMapper;
    private final UserService userService;
    private final LocationManagerRepository locationManagerRepository;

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
                        .user(userService.getCurrentUser())
                        .location(locationEntity)
                        .build();
        locationManagerRepository.save(locationManagerEntry);
        return locationMapper.toDto(locationEntity);
    }

    public LocationDto getLocationById(UUID id) {
        var locationEntity = locationRepository.findById(id).orElseThrow(() -> new LocationNotFoundException());
        return locationMapper.toDto(locationEntity);
    }

    public LocationSectionSubdivision createLocationSectionSubdivision(Locat locationSectionSubdivision) {
        return locationRepository.saveLocationSectionSubdivision(locationSectionSubdivision);
    }
}
