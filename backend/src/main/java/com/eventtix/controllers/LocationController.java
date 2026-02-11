package com.eventtix.controllers;

import com.eventtix.dtos.location.CreateLocationRequest;
import com.eventtix.dtos.ErrorDto;
import com.eventtix.dtos.location.LocationDto;
import com.eventtix.exceptions.LocationNotFoundException;
import com.eventtix.exceptions.SimilarLocationHasAlreadyBeenCreatedException;
import com.eventtix.services.LocationService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/locations")
public class LocationController {
    private final LocationService locationService;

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
}
