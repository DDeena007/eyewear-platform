package com.deena.eyewear.order.client;

import com.deena.eyewear.order.domain.InvalidProductException;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * @author Deena
 */
@Component
public class CatalogClient {

    private final RestClient restClient;

    public CatalogClient(RestClient.Builder loadBalancedRestClientBuilder) {
        this.restClient = loadBalancedRestClientBuilder.baseUrl("http://catalog-service").build();
    }

    public ProductView getProduct(String sku) {
        return restClient.get()
                .uri("/api/catalog/products/{sku}", sku)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                    throw new InvalidProductException(sku);
                })
                .body(ProductView.class);
    }
}
