package com.agrorent;

// ============================================================
//  AgroRentApplication.java
//  Main Entry Point – Spring Boot Application
//
//  Purpose:
//    - Bootstraps the entire Spring Boot application
//    - Triggers component scanning for all @Component,
//      @Service, @Repository, @Controller, @Configuration
//      classes under the "com.agrorent" package
//    - Creates the uploads/images/ directory on startup
//      so that equipment image uploads work out of the box
// ============================================================

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import java.io.File;

// @SpringBootApplication combines:
//   @Configuration     – marks this as a configuration class
//   @EnableAutoConfiguration – auto-configures Spring beans
//   @ComponentScan     – scans "com.agrorent" for all beans
@SpringBootApplication
public class AgroRentApplication {

    // ── main() ───────────────────────────────────────────────
    // This is the Java entry point.
    // SpringApplication.run() starts the embedded Tomcat server,
    // loads all beans, and connects to MongoDB.
    public static void main(String[] args) {
        SpringApplication.run(AgroRentApplication.class, args);
        System.out.println("============================================================");
        System.out.println("  🌾  AgroRent Application Started Successfully!");
        System.out.println("  📍  Backend API: http://localhost:8080/api");
        System.out.println("  🌐  Frontend:    http://localhost:8080/frontend/index.html");
        System.out.println("  🍃  MongoDB:     AgroRentDB");
        System.out.println("============================================================");
    }

    // ── onApplicationReady() ─────────────────────────────────
    // This method runs AFTER the Spring Boot application has
    // fully started. We use it to:
    //   1. Create the uploads/images directory for equipment photos
    //   2. Print a startup banner
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {

        // Create the directory where equipment images will be saved
        // This prevents errors when users upload images on first run
        File uploadDir = new File("uploads/images");
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (created) {
                System.out.println("✅  Created upload directory: uploads/images/");
            }
        } else {
            System.out.println("✅  Upload directory already exists: uploads/images/");
        }
    }
}
