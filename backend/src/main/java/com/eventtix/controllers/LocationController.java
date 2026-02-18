package com.eventtix.controllers;

import com.eventtix.dtos.PageableResponse;
import com.eventtix.dtos.location.CreateLocationRequest;
import com.eventtix.dtos.ErrorDto;
import com.eventtix.dtos.location.GetLocationsRequest;
import com.eventtix.dtos.location.LocationDto;
import com.eventtix.dtos.location.SearchResultsLocationDto;
import com.eventtix.entities.Location;
import com.eventtix.exceptions.location.LocationNotFoundException;
import com.eventtix.exceptions.location.SimilarLocationHasAlreadyBeenCreatedException;
import com.eventtix.mappers.location.LocationMapper;
import com.eventtix.services.LocationService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/locations")
public class LocationController {
    private final LocationService locationService;
    private final LocationMapper locationMapper;

    @PostMapping
    public ResponseEntity<LocationDto> createLocation(@Valid @RequestBody CreateLocationRequest createLocationRequest) {
        return ResponseEntity.ok(locationService.createLocation(createLocationRequest));
    }
    @ExceptionHandler({SimilarLocationHasAlreadyBeenCreatedException.class, LocationNotFoundException.class})
    public ResponseEntity<ErrorDto> handleLocationsExceptions(Exception ex) {
        return ResponseEntity.badRequest().body(new ErrorDto(ex.getMessage()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocationDto> getLocationById(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(locationService.getLocationById(id));
        } catch(LocationNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping
    public ResponseEntity<PageableResponse<SearchResultsLocationDto>> getAllLocations(
            @PageableDefault(page = 0, size = 10, sort="id") Pageable pageable,
            @Valid @ModelAttribute GetLocationsRequest request
            ) {
        System.out.println(request);
        return ResponseEntity.ok(locationService.getAllLocations(pageable, request));
    }
}
