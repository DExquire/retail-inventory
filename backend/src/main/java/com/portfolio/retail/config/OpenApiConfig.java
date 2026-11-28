package com.portfolio.retail.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI retailOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Retail Inventory API")
                .version("1.0.0")
                .description("REST API for managing products, stock levels and inventory statistics.")
                .license(new License().name("MIT")));
    }
}
