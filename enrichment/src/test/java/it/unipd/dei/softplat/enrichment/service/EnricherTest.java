package it.unipd.dei.softplat.enrichment.service;

import it.unipd.dei.softplat.common.EnrichedStation;
import it.unipd.dei.softplat.common.StationReading;
import it.unipd.dei.softplat.common.Weather;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pure unit tests for the enrichment logic (no infrastructure needed). */
class EnricherTest {

    private final Enricher enricher = new Enricher();

    private StationReading reading(String id, int free, int empty) {
        return new StationReading("bikemi", id, "Duomo", 45.46, 9.19,
                free, empty, Instant.now(), new Weather(5, 0, 7));
    }

    @Test
    void emptyStationIsTaggedEmpty() {
        EnrichedStation e = enricher.enrich(reading("s1", 0, 20));
        assertEquals("EMPTY", e.saturation());
        assertEquals(0.0, e.fillRate());
    }

    @Test
    void fullStationIsTaggedFull() {
        EnrichedStation e = enricher.enrich(reading("s2", 19, 1));
        assertEquals("FULL", e.saturation());
    }

    @Test
    void sharpDropIsFlaggedHighDemand() {
        enricher.enrich(reading("s3", 10, 10));          // baseline
        EnrichedStation e = enricher.enrich(reading("s3", 3, 17));  // dropped by 7
        assertTrue(e.highDemand());
        assertEquals(-7, e.deltaBikes());
    }
}
