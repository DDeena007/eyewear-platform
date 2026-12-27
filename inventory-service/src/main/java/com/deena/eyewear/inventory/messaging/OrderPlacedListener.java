package com.deena.eyewear.inventory.messaging;

import com.deena.eyewear.events.InventoryResultEvent;
import com.deena.eyewear.events.OrderPlacedEvent;
import com.deena.eyewear.events.Topics;
import com.deena.eyewear.inventory.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * @author Deena
 */
@Component
public class OrderPlacedListener {

    private static final Logger log = LoggerFactory.getLogger(OrderPlacedListener.class);

    private final InventoryService inventoryService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderPlacedListener(InventoryService inventoryService, KafkaTemplate<String, Object> kafkaTemplate) {
        this.inventoryService = inventoryService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = Topics.ORDER_PLACED)
    public void onOrderPlaced(OrderPlacedEvent event) {
        InventoryResultEvent result = inventoryService.reserve(event);
        log.info("Order {} reservation result: reserved={} reason={}", event.orderId(), result.reserved(), result.reason());
        kafkaTemplate.send(Topics.INVENTORY_RESULT, event.orderId(), result);
    }
}
