package com.agrorent.config;

// ============================================================
//  CorsConfig.java
//  Cross-Origin Resource Sharing (CORS) Configuration
//
//  Purpose:
//    - Allows the frontend (served from file:// or a different
//      port) to communicate with the Spring Boot backend.
//    - Without this, the browser blocks Fetch API calls from
//      the frontend to the backend.
// ============================================================

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    // ── corsConfigurer() ─────────────────────────────────────
    // Returns a WebMvcConfigurer that:
    //   1. Enables CORS for all API endpoints
    //   2. Adds a static resource handler for uploaded images
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {

            // Allow all origins to call our REST APIs.
            // In production, replace "*" with the actual domain.
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("*")                    // Accept requests from any origin
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")                    // Accept all headers
                        .maxAge(3600);                          // Cache preflight response for 1 hour
            }

            // ── Static Resource Handler ───────────────────────
            // Serve uploaded equipment images from the
            // "uploads/images/" directory at the URL path "/images/**"
            // Example: GET /images/tractor.jpg → uploads/images/tractor.jpg
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/images/**")
                        .addResourceLocations("file:uploads/images/");

                // Also serve the frontend folder as static resources
                registry.addResourceHandler("/frontend/**")
                        .addResourceLocations("file:frontend/");
            }
        };
    }
}
