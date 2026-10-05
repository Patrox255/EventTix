package com.eventtix.event;

import com.eventtix.event.dtos.CreateEventRequest;
import com.eventtix.event.dtos.GetEventsRequest;
import com.eventtix.event.dtos.SearchResultsEventDto;
import com.eventtix.event.exceptions.OrganizerNotFoundException;
import com.eventtix.generic.dtos.ErrorDto;
import com.eventtix.generic.dtos.PageableResponse;
import com.eventtix.location.exceptions.LocationNotFoundException;
import com.eventtix.locationSectionSubdivision.exceptions.LocationSectionSubdivisionNotFoundException;
import com.eventtix.locationSectionSubdivision.exceptions.NoLocationSubdivisionSectionFoundOfAnyTypeException;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;

    @GetMapping()
    public ResponseEntity<PageableResponse<SearchResultsEventDto>> getEvents(
            @ModelAttribute @Valid GetEventsRequest getEventsRequest,
            @PageableDefault(size = 10, page = 0, sort="id") Pageable pageable
            ) {
        var res = eventService.getEvents(getEventsRequest, pageable);
        return ResponseEntity.ok(res);
    }

    @ExceptionHandler({LocationNotFoundException.class, LocationSectionSubdivisionNotFoundException.class, OrganizerNotFoundException.class,
            NoLocationSubdivisionSectionFoundOfAnyTypeException.class})
    public ResponseEntity<ErrorDto> handleNotFoundExceptions(RuntimeException ex) {
        return ResponseEntity.badRequest().body(new ErrorDto(ex.getMessage()));
    }
}
