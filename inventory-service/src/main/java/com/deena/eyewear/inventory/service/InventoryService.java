package com.deena.eyewear.inventory.service;

import com.deena.eyewear.events.InventoryResultEvent;
import com.deena.eyewear.events.OrderPlacedEvent;
import com.deena.eyewear.inventory.domain.StockItem;
import com.deena.eyewear.inventory.domain.StockItemRepository;
import com.deena.eyewear.inventory.domain.StockNotFoundException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Deena
 */
@Service
public class InventoryService {

    private final StockItemRepository repository;

    public InventoryService(StockItemRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<StockItem> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public StockItem findBySku(String sku) {
        return repository.findById(sku).orElseThrow(() -> new StockNotFoundException(sku));
    }

    @Transactional
    public StockItem restock(String sku, int quantity) {
        StockItem item = repository.findById(sku).orElseGet(() -> new StockItem(sku, 0));
        item.restock(quantity);
        return repository.save(item);
    }

    @Transactional
    public InventoryResultEvent reserve(OrderPlacedEvent event) {
        Optional<StockItem> stock = repository.findById(event.sku());
        if (stock.isEmpty()) {
            return rejected(event, "SKU not stocked");
        }
        StockItem item = stock.get();
        if (!item.canReserve(event.quantity())) {
            return rejected(event, "Insufficient stock (available " + item.getAvailable() + ")");
        }
        item.reserve(event.quantity());
        repository.save(item);
        return new InventoryResultEvent(event.orderId(), event.sku(), true, "Reserved");
    }

    private InventoryResultEvent rejected(OrderPlacedEvent event, String reason) {
        return new InventoryResultEvent(event.orderId(), event.sku(), false, reason);
    }
}
