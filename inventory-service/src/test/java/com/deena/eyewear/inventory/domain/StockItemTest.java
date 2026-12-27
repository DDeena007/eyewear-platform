package com.deena.eyewear.inventory.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/**
 * @author Deena
 */
class StockItemTest {

    @Test
    void reserveMovesQuantityFromAvailableToReserved() {
        StockItem item = new StockItem("EYE-001", 5);
        item.reserve(2);
        assertThat(item.getAvailable()).isEqualTo(3);
        assertThat(item.getReserved()).isEqualTo(2);
    }

    @Test
    void reserveFailsWhenStockIsInsufficient() {
        StockItem item = new StockItem("EYE-001", 1);
        assertThat(item.canReserve(2)).isFalse();
        assertThatThrownBy(() -> item.reserve(2)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void restockRejectsNonPositiveQuantity() {
        StockItem item = new StockItem("EYE-001", 0);
        assertThatThrownBy(() -> item.restock(0)).isInstanceOf(IllegalArgumentException.class);
    }
}
