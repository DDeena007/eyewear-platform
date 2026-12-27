package com.deena.eyewear.inventory.web;

import com.deena.eyewear.inventory.domain.StockItem;
import com.deena.eyewear.inventory.service.InventoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Deena
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<StockItem> list() {
        return inventoryService.findAll();
    }

    @GetMapping("/{sku}")
    public StockItem get(@PathVariable String sku) {
        return inventoryService.findBySku(sku);
    }

    @PostMapping("/{sku}/restock")
    public StockItem restock(@PathVariable String sku, @Valid @RequestBody RestockRequest request) {
        return inventoryService.restock(sku, request.quantity());
    }
}
