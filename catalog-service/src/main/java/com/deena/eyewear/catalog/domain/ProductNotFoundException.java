package com.deena.eyewear.catalog.domain;

/**
 * @author Deena
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String sku) {
        super("Product not found: " + sku);
    }
}
