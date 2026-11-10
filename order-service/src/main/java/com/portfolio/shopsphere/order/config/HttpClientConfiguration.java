package com.portfolio.shopsphere.order.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpClientConfiguration {
    @Bean
    RestClient catalogRestClient(RestClient.Builder builder,
                                 @Value("${services.catalog-url}") String catalogUrl) {
        return builder.baseUrl(catalogUrl).build();
    }

    @Bean
    RestClient inventoryRestClient(RestClient.Builder builder,
                                   @Value("${services.inventory-url}") String inventoryUrl) {
        return builder.baseUrl(inventoryUrl).build();
    }
}
