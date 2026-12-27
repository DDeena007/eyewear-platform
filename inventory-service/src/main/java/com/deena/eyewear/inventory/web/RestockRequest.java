package com.deena.eyewear.inventory.web;

import jakarta.validation.constraints.Min;

/**
 * @author Deena
 */
public record RestockRequest(@Min(1) int quantity) {
}
