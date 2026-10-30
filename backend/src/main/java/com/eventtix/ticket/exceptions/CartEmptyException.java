package com.eventtix.ticket.exceptions;

import com.eventtix.generic.exceptions.FriendlyException;
import org.springframework.http.HttpStatus;

public class CartEmptyException extends FriendlyException {
    public CartEmptyException() {
        super("The cart is empty. Please add tickets to the cart before proceeding.", HttpStatus.BAD_REQUEST);
    }
}
