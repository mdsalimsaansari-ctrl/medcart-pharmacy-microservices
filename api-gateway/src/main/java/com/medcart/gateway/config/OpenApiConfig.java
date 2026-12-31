package com.medcart.gateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI gatewayOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MedCart API Gateway & Authentication Service")
                        .description("API Documentation for Gateway Routing, User Signup, Login, and JWT Token Management")
                        .version("1.0.0")
                        .contact(new Contact().name("MedCart Team").email("support@medcart.com"))
                        .license(new License().name("Apache 2.0").url("https://springdoc.org")));
    }
}
