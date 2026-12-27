package com.deena.eyewear.catalog.bootstrap;

import com.deena.eyewear.catalog.domain.Product;
import com.deena.eyewear.catalog.domain.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * @author Deena
 */
@Component
public class CatalogSeeder implements ApplicationRunner {

    private final ProductRepository repository;

    public CatalogSeeder(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                new Product("EYE-AVI-001", "Classic Aviator", "Vincent Chase", "SUNGLASSES", "Aviator", new BigDecimal("2499")),
                new Product("EYE-RND-002", "Retro Round", "John Jacobs", "EYEGLASSES", "Round", new BigDecimal("3499")),
                new Product("EYE-WAY-003", "Urban Wayfarer", "Lenskart Air", "EYEGLASSES", "Wayfarer", new BigDecimal("1999")),
                new Product("EYE-CAT-004", "Cat Eye Glam", "Vincent Chase", "SUNGLASSES", "Cat Eye", new BigDecimal("2799")),
                new Product("EYE-RCT-005", "Slim Rectangle", "Lenskart Air", "COMPUTER_GLASSES", "Rectangle", new BigDecimal("1499"))));
    }
}
