package it.unipd.dei.softplat.enrichment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

// Mongo and Elasticsearch repositories live in separate packages so Spring Data
// knows which store each repository belongs to.
@SpringBootApplication
@EnableMongoRepositories(basePackages = "it.unipd.dei.softplat.enrichment.mongo")
@EnableElasticsearchRepositories(basePackages = "it.unipd.dei.softplat.enrichment.elastic")
public class EnrichmentApplication {
    public static void main(String[] args) {
        SpringApplication.run(EnrichmentApplication.class, args);
    }
}
