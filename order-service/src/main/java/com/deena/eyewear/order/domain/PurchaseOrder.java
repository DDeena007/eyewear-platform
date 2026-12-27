package com.deena.eyewear.order.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * @author Deena
 */
@Entity
@Table(name = "purchase_order")
public class PurchaseOrder {

    @Id
    private String id;
    private String customerName;
    private String sku;
    private String productName;
    private int quantity;
    private BigDecimal totalAmount;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private String statusReason;
    private Instant createdAt;
    private Instant updatedAt;

    protected PurchaseOrder() {
    }

    public static PurchaseOrder place(String customerName, String sku, String productName, int quantity, BigDecimal unitPrice) {
        PurchaseOrder order = new PurchaseOrder();
        order.id = UUID.randomUUID().toString();
        order.customerName = customerName;
        order.sku = sku;
        order.productName = productName;
        order.quantity = quantity;
        order.totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
        order.status = OrderStatus.PENDING;
        order.statusReason = "Awaiting inventory reservation";
        order.createdAt = Instant.now();
        order.updatedAt = order.createdAt;
        return order;
    }

    public void confirm(String reason) {
        transition(OrderStatus.CONFIRMED, reason);
    }

    public void reject(String reason) {
        transition(OrderStatus.REJECTED, reason);
    }

    private void transition(OrderStatus target, String reason) {
        if (status != OrderStatus.PENDING) {
            return;
        }
        status = target;
        statusReason = reason;
        updatedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getSku() {
        return sku;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getStatusReason() {
        return statusReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
