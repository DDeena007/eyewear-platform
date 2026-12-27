package com.deena.eyewear.order.client;

import java.math.BigDecimal;

/**
 * @author Deena
 */
public record ProductView(String sku, String name, BigDecimal price) {
}
