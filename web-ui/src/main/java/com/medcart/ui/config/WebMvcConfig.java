package com.medcart.ui.config;

import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/resources/**")
                .addResourceLocations("/resources/");
    }

    /**
     * Fixes IntelliJ multi-module runs where Working Directory defaults to the parent repo root
     * instead of web-ui/, which otherwise causes Tomcat to return 404 for all JSP views.
     */
    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> tomcatDocumentRootCustomizer() {
        return factory -> {
            File direct = new File("src/main/webapp");
            if (direct.isDirectory()) {
                factory.setDocumentRoot(direct);
                return;
            }
            File nested = new File("web-ui/src/main/webapp");
            if (nested.isDirectory()) {
                factory.setDocumentRoot(nested);
            }
        };
    }
}
