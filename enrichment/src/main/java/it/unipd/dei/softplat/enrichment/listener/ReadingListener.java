package it.unipd.dei.softplat.enrichment.listener;

import it.unipd.dei.softplat.common.EnrichedStation;
import it.unipd.dei.softplat.common.StationReading;
import it.unipd.dei.softplat.enrichment.elastic.EnrichedStationDocument;
import it.unipd.dei.softplat.enrichment.elastic.EnrichedStationRepository;
import it.unipd.dei.softplat.enrichment.mongo.RawReading;
import it.unipd.dei.softplat.enrichment.mongo.RawReadingRepository;
import it.unipd.dei.softplat.enrichment.service.Enricher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Consumes readings from RabbitMQ, stores the raw data and indexes the enriched view. */
@Component
public class ReadingListener {

    private static final Logger log = LoggerFactory.getLogger(ReadingListener.class);

    private final Enricher enricher;
    private final RawReadingRepository rawRepo;
    private final EnrichedStationRepository enrichedRepo;

    public ReadingListener(Enricher enricher,
                           RawReadingRepository rawRepo,
                           EnrichedStationRepository enrichedRepo) {
        this.enricher = enricher;
        this.rawRepo = rawRepo;
        this.enrichedRepo = enrichedRepo;
    }

    @RabbitListener(queues = "${app.rabbit.queue}")
    public void onReading(StationReading reading) {
        // 1. keep the raw reading as history
        rawRepo.save(RawReading.from(reading));
        // 2. compute the enriched view and index it for search and aggregations
        EnrichedStation enriched = enricher.enrich(reading);
        enrichedRepo.save(EnrichedStationDocument.from(enriched));
        log.debug("Enriched station {}", reading.stationId());
    }
}
