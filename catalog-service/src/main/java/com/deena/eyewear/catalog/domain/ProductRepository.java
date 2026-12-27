package com.deena.eyewear.catalog.domain;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * @author Deena
 */
public interface ProductRepository extends MongoRepository<Product, String> {

    List<Product> findByCategoryIgnoreCase(String category);
}
