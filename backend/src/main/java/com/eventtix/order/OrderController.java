package com.eventtix.order;

import com.eventtix.generic.dtos.ErrorDto;
import com.eventtix.order.dtos.CheckoutRequest;
import com.eventtix.order.dtos.CheckoutResponse;
import com.eventtix.order.dtos.CreateOrderRequest;
import com.eventtix.order.exceptions.TicketPriceMismatchException;
import com.eventtix.user.auth.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final AuthService authService;

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponse> checkout(@RequestBody @Valid CheckoutRequest body) {
        var curUserId = authService.getAuthUserDetails().getId();

        var res = orderService.checkout(new CreateOrderRequest(
                curUserId,
                body.getBillingDetailsId()
        ));
        return ResponseEntity.ok(res);
    }

    @ExceptionHandler({
            TicketPriceMismatchException.class
    }) public ResponseEntity<ErrorDto> handleTicketPriceMismatchException(TicketPriceMismatchException e) {
        return ResponseEntity.badRequest().body(new ErrorDto(e.getMessage(), e.getMismatches()));
    }
}
