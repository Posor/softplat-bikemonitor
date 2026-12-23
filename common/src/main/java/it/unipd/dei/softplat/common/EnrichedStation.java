package it.unipd.dei.softplat.common;

import java.time.Instant;

/** The enriched view produced by Enrichment and indexed in Elasticsearch. */
public record EnrichedStation(
        String stationId,
        String network,
        String name,
        double latitude,
        double longitude,
        int freeBikes,
        int emptySlots,
        double fillRate,
        String saturation,   // EMPTY / NORMAL / FULL
        int deltaBikes,
        boolean highDemand,
        double rebalancingPriority,
        String area,
        Weather weather,
        Instant timestamp
) {}
