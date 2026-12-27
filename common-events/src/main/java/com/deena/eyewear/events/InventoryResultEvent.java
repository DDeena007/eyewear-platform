package com.deena.eyewear.events;

/**
 * @author Deena
 */
public record InventoryResultEvent(String orderId, String sku, boolean reserved, String reason) {
}
