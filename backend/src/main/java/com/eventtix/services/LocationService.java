package com.eventtix.services;

import com.eventtix.dtos.PageableResponse;
import com.eventtix.dtos.location.CreateLocationRequest;
import com.eventtix.dtos.location.GetLocationsRequest;
import com.eventtix.dtos.location.LocationDto;
import com.eventtix.dtos.location.SearchResultsLocationDto;
import com.eventtix.entities.Location;
import com.eventtix.entities.LocationManager;
import com.eventtix.entities.LocationSectionSubdivision;
import com.eventtix.exceptions.location.LocationNotFoundException;
import com.eventtix.exceptions.location.SimilarLocationHasAlreadyBeenCreatedException;
import com.eventtix.mappers.location.LocationMapper;
import com.eventtix.repositories.LocationManagerRepository;
import com.eventtix.repositories.LocationRepository;
import com.eventtix.services.user.AuthService;
import com.eventtix.specifications.LocationSpec;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LocationService {
    private final LocationRepository locationRepository;
    private final GeometryService geometryService;
    private final LocationMapper locationMapper;
    private final LocationManagerRepository locationManagerRepository;
    private final AuthService authService;
    private final LocationSpec locationSpec;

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
        var locationEntity = locationRepository.findById(id).orElseThrow(LocationNotFoundException::new);
        var locationDto = locationMapper.toDto(locationEntity);
        locationDto.setMaxCapacity(locationEntity.getSubdivisionsMaxCapacity());
        locationDto.setSubdivisionsIds(locationEntity.getLocationSectionSubdivisionsIds());

        return locationDto;
    }

    public PageableResponse<SearchResultsLocationDto> getAllLocations(Pageable pageable, GetLocationsRequest request) {
        Specification<Location> spec = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        spec = spec.and(locationSpec.belongsToAGivenCity(request.getCity()));
        spec = spec.and(locationSpec.isLocationWithinSpecificRadius(request.getLatitude(), request.getLongitude(), request.getRadiusInKm()));
        spec = spec.and(locationSpec.hasMinimumCapacity(request.getMinCapacity()));

        PageRequest pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());
        var locationsPage = locationRepository.findAll(spec, pageRequest);
        return new PageableResponse<SearchResultsLocationDto>(locationsPage.getTotalPages(), locationsPage.getTotalElements(), locationsPage.getContent()
                .stream()
                .map(loc -> {
                    var mapped = locationMapper.toSearchResultsDto(loc);

                    Point userPoint = null;
                    if (request.getLatitude() != null && request.getLongitude() != null) {
                        userPoint = geometryService.createPoint(request.getLongitude(), request.getLatitude());
                    }

                    if (userPoint != null) {
                        double dist = geometryService.calculateDistanceInKm(userPoint, loc.getLocation());
                        mapped.setDistanceInKm(dist);
                    }

                    mapped.setMaxCapacity(loc.getSubdivisionsMaxCapacity());
                    mapped.setSubdivisionIds(loc.getLocationSectionSubdivisionsIds());
                    return mapped;
                })
                .toList());
    }


}
