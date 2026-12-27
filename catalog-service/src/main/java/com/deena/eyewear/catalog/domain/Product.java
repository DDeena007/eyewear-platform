package com.deena.eyewear.catalog.domain;

import java.math.BigDecimal;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * @author Deena
 */
@Document("products")
public record Product(@Id String sku, String name, String brand, String category, String frameShape, BigDecimal price) {
}
