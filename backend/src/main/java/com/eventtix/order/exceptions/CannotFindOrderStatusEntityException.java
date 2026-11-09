package com.eventtix.order.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import com.eventtix.order.entities.OrderStatusEnum;
import org.springframework.http.HttpStatus;

public class CannotFindOrderStatusEntityException extends FriendlyException {
    public CannotFindOrderStatusEntityException(OrderStatusEnum orderStatusEnum) {
        super("Cannot find OrderStatus entity for status: " + orderStatusEnum, HttpStatus.BAD_REQUEST);
    }
}
