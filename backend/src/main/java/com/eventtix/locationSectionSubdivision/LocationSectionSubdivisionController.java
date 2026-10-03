package com.eventtix.locationSectionSubdivision;

import com.eventtix.generic.dtos.ErrorDto;
import com.eventtix.locationSectionSubdivision.dtos.CreateLocationSectionSubdivisionRequest;
import com.eventtix.locationSectionSubdivision.dtos.LocationSectionSubdivisionDto;
import com.eventtix.locationSectionSubdivision.exceptions.GridSizeExceededException;
import com.eventtix.locationSectionSubdivision.exceptions.LocationSectionSubdivisionNotFoundException;
import com.eventtix.locationSectionSubdivision.exceptions.SeatedSectionNotFoundException;
import com.eventtix.location.exceptions.UserNotAllowedToEditLocationDataException;
import com.eventtix.locationSectionSubdivision.mappers.LocationSectionSubdivisionMapper;
import com.eventtix.locationSectionSubdivision.mappers.SeatedSectionMapper;
import com.eventtix.user.auth.AuthService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@Slf4j
@RequestMapping("/location-section-subdivisions")
@AllArgsConstructor
public class LocationSectionSubdivisionController {
    private final LocationSectionSubdivisionService locationSectionSubdivisionService;
    private final LocationSectionSubdivisionMapper locationSectionSubdivisionMapper;
    private final AuthService authService;
    private final SeatedSectionMapper seatedSectionMapper;

    @PostMapping
    public ResponseEntity<Void> createLocationSectionSubdivision(
            @Valid @RequestBody CreateLocationSectionSubdivisionRequest request,
            UriComponentsBuilder uriComponentsBuilder
            ) {
        var curUserId = authService.getAuthUserDetails().getId();
        locationSectionSubdivisionService.isUserAllowedToManageLocationSectionSubdivision(request.getLocationId(), curUserId);
        log.info("Creating location section subdivision with request: {}", request);
        var res = locationSectionSubdivisionService.createLocationSectionSubdivision(request, curUserId);
        var uri = uriComponentsBuilder.path("/location-section-subdivisions/{id}").buildAndExpand(res.getId()).toUri();
        return ResponseEntity.created(uri).build();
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
