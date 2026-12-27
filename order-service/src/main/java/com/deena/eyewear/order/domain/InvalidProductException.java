package com.deena.eyewear.order.domain;

/**
 * @author Deena
 */
public class InvalidProductException extends RuntimeException {

    public InvalidProductException(String sku) {
        super("Unknown product: " + sku);
    }
}
