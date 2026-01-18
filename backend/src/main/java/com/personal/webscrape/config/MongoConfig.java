package com.personal.webscrape.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import lombok.Data;
import org.bson.UuidRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@Data
@EnableMongoRepositories(basePackages = "com.personal.webscrape.repository")
@EnableMongoAuditing
public class MongoConfig extends AbstractMongoClientConfiguration {
    @Value(value = "${spring.mongodb.uri}")
    private String mongoUri;

    @Value("${spring.mongodb.database}")
    private String databaseName;

    @Override
    protected String getDatabaseName() {
        return databaseName;
    }

    @Override
    public MongoClient mongoClient() {
        ConnectionString connectionString = new ConnectionString(mongoUri);
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .build();
        return MongoClients.create(settings);
    }

    @Bean
    public MongoDatabase mongoDatabase() {
        MongoClient client = mongoClient();

        // Defensive check - should never be null due to Spring's bean lifecycle guarantees,
        // but we check anyway to fail fast with a clear error message if something is wrong
        if (client == null) {
            throw new IllegalStateException(
                    "MongoClient is not initialized. This indicates a problem with Spring context initialization."
            );
        }

        return client.getDatabase(databaseName);
    }
}
