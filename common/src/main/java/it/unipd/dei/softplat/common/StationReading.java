package it.unipd.dei.softplat.common;

import java.time.Instant;

/** A single station snapshot published by Ingestion onto RabbitMQ. */
public record StationReading(
        String network,
        String stationId,
        String name,
        double latitude,
        double longitude,
        int freeBikes,
        int emptySlots,
        Instant timestamp,
        Weather weather
) {}
