package com.eventtix.controllers;

import com.eventtix.dtos.ErrorDto;
import com.eventtix.dtos.location.CreateLocationSectionSubdivisionRequest;
import com.eventtix.dtos.location.LocationSectionSubdivisionDto;
import com.eventtix.exceptions.location.GridSizeExceededException;
import com.eventtix.exceptions.location.LocationSectionSubdivisionNotFoundException;
import com.eventtix.exceptions.location.UserNotAllowedToEditLocationDataException;
import com.eventtix.mappers.location.LocationSectionSubdivisionMapper;
import com.eventtix.services.LocationSectionSubdivisionService;
import com.eventtix.services.user.AuthService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/location-section-subdivisions")
@AllArgsConstructor
public class LocationSectionSubdivisionController {
    private final LocationSectionSubdivisionService locationSectionSubdivisionService;
    private final LocationSectionSubdivisionMapper locationSectionSubdivisionMapper;
    private final AuthService authService;

    @PostMapping
    public ResponseEntity<LocationSectionSubdivisionDto> createLocationSectionSubdivision(
            @Valid @RequestBody CreateLocationSectionSubdivisionRequest request
            ) {
        locationSectionSubdivisionService.isUserAllowedToManageLocationSectionSubdivision(request.getLocationId(), authService.getAuthUserDetails().getId());
        return ResponseEntity.ok(locationSectionSubdivisionMapper.toDto(locationSectionSubdivisionService.createLocationSectionSubdivision(request)));
    }

    @ExceptionHandler({LocationSectionSubdivisionNotFoundException.class, GridSizeExceededException.class})
    public ResponseEntity<ErrorDto> handleLocationNotFoundException(Exception ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorDto(ex.getMessage()));
    }

    @ExceptionHandler(UserNotAllowedToEditLocationDataException.class)
    public ResponseEntity<ErrorDto> handleUserNotAllowedToEditLocationDataException(UserNotAllowedToEditLocationDataException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorDto(ex.getMessage()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getLocationSectionSubdivision(
            @PathVariable(name = "id") Long id
    ) {
        try {
            return ResponseEntity.ok(locationSectionSubdivisionMapper.toDto(locationSectionSubdivisionService.getLocationSectionSubdivisionById(id)));
        } catch (LocationSectionSubdivisionNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(ex.getMessage()));
        }
    }
}
