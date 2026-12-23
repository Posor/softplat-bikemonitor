package it.unipd.dei.softplat.enrichment.mongo;

import it.unipd.dei.softplat.common.StationReading;
import it.unipd.dei.softplat.common.Weather;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** Raw station reading kept as history in MongoDB. */
@Document("raw_readings")
public class RawReading {

    @Id
    private String id;
    private String network;
    private String stationId;
    private String name;
    private double latitude;
    private double longitude;
    private int freeBikes;
    private int emptySlots;
    private Instant timestamp;
    private Weather weather;

    public RawReading() {
    }

    public static RawReading from(StationReading r) {
        RawReading d = new RawReading();
        d.id = r.stationId() + "@" + r.timestamp();   // deterministic id -> reprocessing is idempotent
        d.network = r.network();
        d.stationId = r.stationId();
        d.name = r.name();
        d.latitude = r.latitude();
        d.longitude = r.longitude();
        d.freeBikes = r.freeBikes();
        d.emptySlots = r.emptySlots();
        d.timestamp = r.timestamp();
        d.weather = r.weather();
        return d;
    }
}
