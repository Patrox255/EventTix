package com.eventtix.order;

import com.eventtix.generic.dtos.ErrorDto;
import com.eventtix.generic.dtos.PageableResponse;
import com.eventtix.order.dtos.*;
import com.eventtix.order.exceptions.TicketPriceMismatchException;
import com.eventtix.payment.OrderPaymentReconciler;
import com.eventtix.user.auth.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final AuthService authService;
    private final OrderPaymentReconciler orderPaymentReconciler;

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponse> checkout(@RequestBody @Valid CheckoutRequest body) {
        var curUserId = authService.getAuthUserDetails().getId();

        var res = orderService.checkout(new CreateOrderRequest(
                curUserId,
                body.getBillingDetailsId()
        ));
        return ResponseEntity.ok(res);
    }

    @GetMapping("/by-session/{sessionId}")
    public ResponseEntity<BriefUserOrderDto> getOrderInfoBySessionIdAfterCheckout(
            @PathVariable("sessionId") String sessionId) {
        orderPaymentReconciler.reconcileAfterCheckout(sessionId);
        var orderInfo = orderService.getOrderInfoBySessionIdAfterCheckout(sessionId);
        return ResponseEntity.ok(orderInfo);
    }

    @GetMapping()
    public ResponseEntity<PageableResponse<BriefUserOrderDto>> getOrders(
            @Valid @ModelAttribute GetOrdersRequest getOrdersRequest,
            @PageableDefault(size = 10, page = 0, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(orderService.getOrders(getOrdersRequest, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserOrderDetailsDto> getOrderDetails(
            @PathVariable("id") UUID orderId
    ) {
        return ResponseEntity.ok(orderService.getUserOrderDetailsById(orderId));
    }

    @ExceptionHandler({
            TicketPriceMismatchException.class
    })
    public ResponseEntity<ErrorDto> handleTicketPriceMismatchException(TicketPriceMismatchException e) {
        return ResponseEntity.badRequest().body(new ErrorDto(e.getMessage(), e.getMismatches()));
    }
}
