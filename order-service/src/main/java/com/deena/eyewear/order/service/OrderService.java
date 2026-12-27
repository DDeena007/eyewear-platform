package com.deena.eyewear.order.service;

import com.deena.eyewear.events.InventoryResultEvent;
import com.deena.eyewear.events.OrderPlacedEvent;
import com.deena.eyewear.events.Topics;
import com.deena.eyewear.order.client.CatalogClient;
import com.deena.eyewear.order.client.ProductView;
import com.deena.eyewear.order.domain.OrderNotFoundException;
import com.deena.eyewear.order.domain.PurchaseOrder;
import com.deena.eyewear.order.domain.PurchaseOrderRepository;
import java.util.List;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Deena
 */
@Service
public class OrderService {

    private final PurchaseOrderRepository repository;
    private final CatalogClient catalogClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderService(PurchaseOrderRepository repository, CatalogClient catalogClient,
                        KafkaTemplate<String, Object> kafkaTemplate) {
        this.repository = repository;
        this.catalogClient = catalogClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public PurchaseOrder placeOrder(String customerName, String sku, int quantity) {
        ProductView product = catalogClient.getProduct(sku);
        PurchaseOrder order = repository.save(
                PurchaseOrder.place(customerName, product.sku(), product.name(), quantity, product.price()));
        kafkaTemplate.send(Topics.ORDER_PLACED, order.getId(),
                new OrderPlacedEvent(order.getId(), order.getSku(), order.getQuantity()));
        return order;
    }

    @Transactional
    public void applyInventoryResult(InventoryResultEvent event) {
        PurchaseOrder order = repository.findById(event.orderId())
                .orElseThrow(() -> new OrderNotFoundException(event.orderId()));
        if (event.reserved()) {
            order.confirm(event.reason());
        } else {
            order.reject(event.reason());
        }
        repository.save(order);
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrder> findAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public PurchaseOrder findById(String id) {
        return repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}
