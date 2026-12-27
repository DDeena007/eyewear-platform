package com.deena.eyewear.events;

/**
 * @author Deena
 */
public record OrderPlacedEvent(String orderId, String sku, int quantity) {
}
