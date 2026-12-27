package com.deena.eyewear.inventory.domain;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author Deena
 */
public interface StockItemRepository extends JpaRepository<StockItem, String> {
}
