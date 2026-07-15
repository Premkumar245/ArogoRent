package com.agrorent.config;

// ============================================================
//  MongoConfig.java
//  MongoDB Configuration for AgroRent Application
//
//  Purpose:
//    - Configures the MongoDB connection
//    - Enables auto-index creation for @Indexed fields
//    - Sets up MongoTemplate bean for custom queries
// ============================================================

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
// Tell Spring where to find all MongoDB repository interfaces
@EnableMongoRepositories(basePackages = "com.agrorent.repository")
public class MongoConfig extends AbstractMongoClientConfiguration {

    // Read the database name from application.properties
    @Value("${spring.data.mongodb.database}")
    private String databaseName;

    // Read the MongoDB URI from application.properties
    @Value("${spring.data.mongodb.uri}")
    private String mongoUri;

    // ── getDatabaseName() ────────────────────────────────────
    // Returns the name of the MongoDB database to use.
    // Spring Data MongoDB requires this method to be overridden.
    @Override
    protected String getDatabaseName() {
        return databaseName;
    }

    // ── mongoClient() ────────────────────────────────────────
    // Creates and returns a MongoClient bean.
    // MongoClient manages the connection pool to MongoDB.
    @Override
    public MongoClient mongoClient() {
        return MongoClients.create(mongoUri);
    }

    // ── mongoTemplate() ─────────────────────────────────────
    // MongoTemplate is used for advanced/custom MongoDB queries
    // beyond what MongoRepository provides.
    @Bean
    public MongoTemplate mongoTemplate() throws Exception {
        return new MongoTemplate(mongoClient(), getDatabaseName());
    }

    // ── autoIndexCreation ────────────────────────────────────
    // Enable automatic index creation for @Indexed, @CompoundIndex
    // annotations on model classes. Important for performance.
    @Override
    protected boolean autoIndexCreation() {
        return true;
    }
}
