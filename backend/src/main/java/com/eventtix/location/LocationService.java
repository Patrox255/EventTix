package com.eventtix.location;

import com.eventtix.generic.dtos.PageableResponse;
import com.eventtix.location.dtos.*;
import com.eventtix.location.entities.Location;
import com.eventtix.location.entities.LocationManager;
import com.eventtix.location.exceptions.LocationNotFoundException;
import com.eventtix.location.exceptions.SimilarLocationHasAlreadyBeenCreatedException;
import com.eventtix.user.auth.AuthService;
import com.eventtix.user.entities.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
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
    public LocationBaseDto createLocation(CreateLocationRequest createLocationRequest) {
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

    public LocationWithAuthInfoAndSubdivisionsInfoDto getLocationById(UUID id) {
        var locationEntity = locationRepository.findLocationWithManagersById(id).orElseThrow(LocationNotFoundException::new);
        log.info("Location entity: {}", locationEntity.toString());
        var locationDto = locationMapper.toDtoWithAuthInfoAndSubdivisionsInfo(locationEntity);

        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            var locationManagers = locationEntity.getLocationManagers();
            boolean isLocationManager = locationManagers
                    .stream()
                    .anyMatch(locationManager -> locationManager.getUser().getId().equals(currentUser.getId()));
            locationDto.setIsLocationManager(isLocationManager);
        }

        locationDto.setMaxCapacity(locationEntity.getSubdivisionsMaxCapacity());
        locationDto.setSubdivisionsInfo(locationEntity.getLocationSectionSubdivisionInfos());

        return locationDto;
    }

    public PageableResponse<SearchResultsLocationDto> getAllLocations(Pageable pageable, GetLocationsRequest request) {
        Specification<Location> spec = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        var latitude = request.getCoordinates() != null ? request.getCoordinates().getLatitude() : null;
        var longitude = request.getCoordinates() != null ? request.getCoordinates().getLongitude() : null;

        spec = spec.and(LocationSpec.belongsToAGivenCity(request.getCity()));
        var locationPoint = request.getCoordinates() == null ? null : geometryService.createPoint(longitude, latitude);
        spec = spec.and(LocationSpec.isLocationWithinSpecificRadius(locationPoint, request.getRadiusInKm()));
        spec = spec.and(LocationSpec.hasMinimumCapacity(request.getMinCapacity()));

        PageRequest pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());
        var locationsPage = locationRepository.findAll(spec, pageRequest);
        return new PageableResponse<SearchResultsLocationDto>(locationsPage.getTotalPages(), locationsPage.getTotalElements(), locationsPage.getContent()
                .stream()
                .map(loc -> {
                    var mapped = locationMapper.toSearchResultsDto(loc);
                    var dist = geometryService.getDistanceBetweenTwoLocations(latitude, longitude, loc.getLocation());
                    if (dist != null)
                        mapped.setDistanceInKm(dist);

                    mapped.setMaxCapacity(loc.getSubdivisionsMaxCapacity());
                    mapped.setSubdivisionsInfo(loc.getLocationSectionSubdivisionInfos());
                    return mapped;
                })
                .toList());
    }


}
