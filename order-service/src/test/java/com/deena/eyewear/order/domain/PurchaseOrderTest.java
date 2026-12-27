package com.deena.eyewear.order.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * @author Deena
 */
class PurchaseOrderTest {

    @Test
    void placeCalculatesTotalAndStartsPending() {
        PurchaseOrder order = PurchaseOrder.place("Deena", "EYE-001", "Aviator", 3, new BigDecimal("1000"));
        assertThat(order.getTotalAmount()).isEqualByComparingTo("3000");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void finalStatusIsNotOverwritten() {
        PurchaseOrder order = PurchaseOrder.place("Deena", "EYE-001", "Aviator", 1, BigDecimal.TEN);
        order.confirm("Reserved");
        order.reject("Late duplicate");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }
}
