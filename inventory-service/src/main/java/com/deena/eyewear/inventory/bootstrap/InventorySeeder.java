package com.deena.eyewear.inventory.bootstrap;

import com.deena.eyewear.inventory.domain.StockItem;
import com.deena.eyewear.inventory.domain.StockItemRepository;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * @author Deena
 */
@Component
public class InventorySeeder implements ApplicationRunner {

    private final StockItemRepository repository;

    public InventorySeeder(StockItemRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                new StockItem("EYE-AVI-001", 25),
                new StockItem("EYE-RND-002", 10),
                new StockItem("EYE-WAY-003", 40),
                new StockItem("EYE-CAT-004", 3),
                new StockItem("EYE-RCT-005", 0)));
    }
}
