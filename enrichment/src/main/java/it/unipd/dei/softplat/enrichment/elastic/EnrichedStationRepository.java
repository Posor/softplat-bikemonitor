package it.unipd.dei.softplat.enrichment.elastic;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface EnrichedStationRepository
        extends ElasticsearchRepository<EnrichedStationDocument, String> {
}
