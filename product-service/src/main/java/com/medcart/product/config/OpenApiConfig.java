package com.medcart.product.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI productServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MedCart Product Catalog Service")
                        .description("API Documentation for Groceries Catalog, SKU Lookup, Categories, and Products CRUD")
                        .version("1.0.0")
                        .contact(new Contact().name("MedCart Team").email("support@medcart.com"))
                        .license(new License().name("Apache 2.0").url("https://springdoc.org")));
    }
}
