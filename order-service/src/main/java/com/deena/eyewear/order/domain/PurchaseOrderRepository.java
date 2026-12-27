package com.deena.eyewear.order.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author Deena
 */
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, String> {

    List<PurchaseOrder> findAllByOrderByCreatedAtDesc();
}
