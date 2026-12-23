package it.unipd.dei.softplat.enrichment.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface RawReadingRepository extends MongoRepository<RawReading, String> {
}
