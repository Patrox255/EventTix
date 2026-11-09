package com.eventtix.ticket;

import com.eventtix.event.exceptions.EventNotFoundException;
import com.eventtix.generic.dtos.ErrorDto;
import com.eventtix.generic.exceptions.FriendlyException;
import com.eventtix.locationSectionSubdivision.exceptions.SeatedSectionNotFoundException;
import com.eventtix.locationSectionSubdivision.exceptions.StandingSectionNotFoundException;
import com.eventtix.ticket.dtos.CreateTicketRequest;
import com.eventtix.ticket.dtos.TicketDto;
import com.eventtix.user.auth.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService ticketService;
    private final AuthService authService;

    @PostMapping("/add-to-cart")
    public ResponseEntity<Void> addTicketToCart(@Valid @RequestBody CreateTicketRequest request) {
        var loggedUserId = authService.getAuthUserDetails().getId();
        ticketService.addTicketToCart(request, loggedUserId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/cart")
    public ResponseEntity<List<TicketDto>> getTicketsInCart() {
        var loggedUserId = authService.getAuthUserDetails().getId();
        var ticketsInCart = ticketService.getTicketsInUserCart(loggedUserId);
        return ResponseEntity.ok(ticketsInCart);
    }

    @PostMapping("/cart/{id}")
    public ResponseEntity<Void> removeTicketFromCart(@PathVariable("id") UUID ticketId) {
        var loggedUserId = authService.getAuthUserDetails().getId();
        ticketService.removeTicketFromCart(ticketId, loggedUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/cart/reservation")
    public ResponseEntity<Void> reserveTicketsInCart() {
        var loggedUserId = authService.getAuthUserDetails().getId();
        ticketService.startReservationOfUserCart(loggedUserId);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler({
            StandingSectionNotFoundException.class,
            SeatedSectionNotFoundException.class,
            EventNotFoundException.class
    }) public ResponseEntity<ErrorDto> handleNotFoundExceptions(FriendlyException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorDto(e.getMessage()));
    }
}
