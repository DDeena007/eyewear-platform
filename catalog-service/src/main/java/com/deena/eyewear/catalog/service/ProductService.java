package com.deena.eyewear.catalog.service;

import com.deena.eyewear.catalog.domain.Product;
import com.deena.eyewear.catalog.domain.ProductNotFoundException;
import com.deena.eyewear.catalog.domain.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * @author Deena
 */
@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll(String category) {
        if (category == null || category.isBlank()) {
            return repository.findAll();
        }
        return repository.findByCategoryIgnoreCase(category);
    }

    public Product findBySku(String sku) {
        return repository.findById(sku).orElseThrow(() -> new ProductNotFoundException(sku));
    }
}
