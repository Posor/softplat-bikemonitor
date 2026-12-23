package it.unipd.dei.softplat.gateway.elastic;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface StationRepository extends ElasticsearchRepository<StationDocument, String> {
    List<StationDocument> findBySaturation(String saturation);
    List<StationDocument> findByArea(String area);
    List<StationDocument> findByNameContaining(String namePart);
}
