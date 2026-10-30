package com.eventtix.order;

import com.eventtix.generic.dtos.ErrorDto;
import com.eventtix.order.dtos.CreateOrderRequest;
import com.eventtix.order.exceptions.TicketPriceMismatchException;
import com.eventtix.user.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final AuthService authService;

    @PostMapping("/checkout")
    public void checkout() {
        var curUserId = authService.getAuthUserDetails().getId();
        orderService.checkout(new CreateOrderRequest(curUserId));
    }

    @ExceptionHandler({
            TicketPriceMismatchException.class
    }) public ResponseEntity<ErrorDto> handleTicketPriceMismatchException(TicketPriceMismatchException e) {
        return ResponseEntity.badRequest().body(new ErrorDto(e.getMessage(), e.getMismatches()));
    }
}
