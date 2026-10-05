package com.eventtix.location;

import com.eventtix.event.EventService;
import com.eventtix.event.dtos.CreateEventRequest;
import com.eventtix.event.entities.Event;
import com.eventtix.event.exceptions.OrganizerNotFoundException;
import com.eventtix.generic.dtos.PageableResponse;
import com.eventtix.generic.dtos.ErrorDto;
import com.eventtix.location.dtos.SearchResultsLocationDto;
import com.eventtix.location.dtos.CreateLocationRequest;
import com.eventtix.location.dtos.GetLocationsRequest;
import com.eventtix.location.dtos.LocationDto;
import com.eventtix.location.exceptions.LocationNotFoundException;
import com.eventtix.location.exceptions.SimilarLocationHasAlreadyBeenCreatedException;
import com.eventtix.locationSectionSubdivision.exceptions.LocationSectionSubdivisionNotFoundException;
import com.eventtix.locationSectionSubdivision.exceptions.NoLocationSubdivisionSectionFoundOfAnyTypeException;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/locations")
public class LocationController {
    private final LocationService locationService;
    private final LocationMapper locationMapper;
    private final EventService eventService;

    @PostMapping
    public ResponseEntity<Void> createLocation(
            @Valid @RequestBody CreateLocationRequest createLocationRequest,
            UriComponentsBuilder uriComponentsBuilder
    ) {
        var res = locationService.createLocation(createLocationRequest);
        var uri = uriComponentsBuilder.path("/locations/{id}").buildAndExpand(res.getId()).toUri();
        return ResponseEntity.created(uri).build();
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
        return ResponseEntity.ok(locationService.getAllLocations(pageable, request));
    }

    @PostMapping("/{id}/events")
    public ResponseEntity<?> createEvent(
            @Valid @RequestBody CreateEventRequest request,
            @PathVariable UUID id,
            UriComponentsBuilder uriComponentsBuilder
    ) {
        Event event;
        try {
            event = eventService.createEvent(request, id);
        } catch (LocationNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(ex.getMessage()));
        }
        var eventId = event.getId();
        var uri = uriComponentsBuilder.path("/events/{id}").buildAndExpand(eventId).toUri();
        return ResponseEntity.created(uri).build();
    }

    @ExceptionHandler({LocationSectionSubdivisionNotFoundException.class, OrganizerNotFoundException.class,
            NoLocationSubdivisionSectionFoundOfAnyTypeException.class})
    public ResponseEntity<ErrorDto> handleNotFoundExceptions(RuntimeException ex) {
        return ResponseEntity.badRequest().body(new ErrorDto(ex.getMessage()));
    }
}
