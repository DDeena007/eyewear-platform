package com.deena.eyewear.inventory.domain;

/**
 * @author Deena
 */
public class StockNotFoundException extends RuntimeException {

    public StockNotFoundException(String sku) {
        super("No stock record for " + sku);
    }
}
