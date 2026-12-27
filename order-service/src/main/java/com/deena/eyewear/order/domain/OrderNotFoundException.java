package com.deena.eyewear.order.domain;

/**
 * @author Deena
 */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String id) {
        super("Order not found: " + id);
    }
}
