package com.deena.eyewear.catalog.web;

import com.deena.eyewear.catalog.domain.Product;
import com.deena.eyewear.catalog.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Deena
 */
@RestController
@RequestMapping("/api/catalog/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> list(@RequestParam(required = false) String category) {
        return productService.findAll(category);
    }

    @GetMapping("/{sku}")
    public Product get(@PathVariable String sku) {
        return productService.findBySku(sku);
    }
}
