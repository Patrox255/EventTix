package com.eventtix.locationSectionSubdivision;

import com.eventtix.generic.dtos.ErrorDto;
import com.eventtix.locationSectionSubdivision.dtos.CreateLocationSectionSubdivisionRequest;
import com.eventtix.locationSectionSubdivision.dtos.LocationSectionSubdivisionDto;
import com.eventtix.event.exceptions.GridSizeExceededException;
import com.eventtix.event.exceptions.LocationSectionSubdivisionNotFoundException;
import com.eventtix.event.exceptions.SeatedSectionNotFoundException;
import com.eventtix.location.UserNotAllowedToEditLocationDataException;
import com.eventtix.event.mappers.LocationSectionSubdivisionMapper;
import com.eventtix.event.mappers.SeatedSectionMapper;
import com.eventtix.user.auth.AuthService;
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
    private final SeatedSectionMapper seatedSectionMapper;

    @PostMapping
    public ResponseEntity<LocationSectionSubdivisionDto> createLocationSectionSubdivision(
            @Valid @RequestBody CreateLocationSectionSubdivisionRequest request
            ) {
        var curUserId = authService.getAuthUserDetails().getId();
        locationSectionSubdivisionService.isUserAllowedToManageLocationSectionSubdivision(request.getLocationId(), curUserId);
        return ResponseEntity.ok(locationSectionSubdivisionMapper.toDto(locationSectionSubdivisionService.createLocationSectionSubdivision(
                request, curUserId)));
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
            return ResponseEntity.ok(locationSectionSubdivisionService.getLocationSectionSubdivisionDtoOnlyWithSeatedSectionsSeatsAmountById(id));
        } catch (LocationSectionSubdivisionNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(ex.getMessage()));
        }
    }

    @GetMapping("/{id}/seated-sections/{seatedSectionId}")
    public ResponseEntity<?> getSeatedSectionData(
            @PathVariable(name="id") Long locationSectionSubdivisionId,
            @PathVariable(name="seatedSectionId") Long seatedSectionId
    ) {
        var seatedSection = locationSectionSubdivisionService.getSeatedSectionWithSeatsWithinSubdivisionById(seatedSectionId, locationSectionSubdivisionId);
        return ResponseEntity.ok(seatedSectionMapper.toDtoWithSeatsData(seatedSection));
    }

    @ExceptionHandler(SeatedSectionNotFoundException.class)
    public ResponseEntity<ErrorDto> handleSeatedSectionNotFoundException(SeatedSectionNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(ex.getMessage()));
    }
}
