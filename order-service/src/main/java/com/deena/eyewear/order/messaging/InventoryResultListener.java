package com.deena.eyewear.order.messaging;

import com.deena.eyewear.events.InventoryResultEvent;
import com.deena.eyewear.events.Topics;
import com.deena.eyewear.order.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * @author Deena
 */
@Component
public class InventoryResultListener {

    private static final Logger log = LoggerFactory.getLogger(InventoryResultListener.class);

    private final OrderService orderService;

    public InventoryResultListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(topics = Topics.INVENTORY_RESULT)
    public void onInventoryResult(InventoryResultEvent event) {
        log.info("Inventory result for order {}: reserved={}", event.orderId(), event.reserved());
        orderService.applyInventoryResult(event);
    }
}
