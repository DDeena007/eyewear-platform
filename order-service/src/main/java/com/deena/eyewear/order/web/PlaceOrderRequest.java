package com.deena.eyewear.order.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * @author Deena
 */
public record PlaceOrderRequest(@NotBlank String customerName, @NotBlank String sku, @Min(1) @Max(10) int quantity) {
}
