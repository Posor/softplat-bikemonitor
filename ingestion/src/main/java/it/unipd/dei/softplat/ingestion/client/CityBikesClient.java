package it.unipd.dei.softplat.ingestion.client;

import it.unipd.dei.softplat.common.StationReading;
import it.unipd.dei.softplat.common.Weather;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// Fetches the live station state from the CityBikes API (no API key).
@Component
public class CityBikesClient {

    private static final Logger log = LoggerFactory.getLogger(CityBikesClient.class);

    private final RestClient http = RestClient.create();

    @Value("${app.citybikes.url}") private String url;
    @Value("${app.network}") private String network;

    public List<StationReading> fetchStations(Weather weather) {
        List<StationReading> out = new ArrayList<>();
        NetworkResponse resp = http.get().uri(url).retrieve().body(NetworkResponse.class);
        if (resp == null || resp.network() == null || resp.network().stations() == null) {
            return out;
        }
        for (Station s : resp.network().stations()) {
            out.add(new StationReading(
                    network, s.id(), s.name(),
                    s.latitude(), s.longitude(),
                    s.free_bikes(), s.empty_slots(),
                    parseTimestamp(s.timestamp()),
                    weather));
        }
        return out;
    }

    // CityBikes sends dates like "2026-12-27T17:25:25.170095+00:00Z", with an extra Z that Java refuses.
    static Instant parseTimestamp(String raw) {
        if (raw != null) {
            String clean = raw.replaceFirst("([+-]\\d{2}:\\d{2})Z$", "$1");
            try {
                return OffsetDateTime.parse(clean).toInstant();
            } catch (DateTimeParseException e) {
                // unknown format: handled below
            }
        }
        log.warn("Unreadable CityBikes timestamp '{}', using the current time", raw);
        return Instant.now();
    }

    // minimal mapping of the CityBikes JSON (unknown fields such as "extra" are ignored)
    record NetworkResponse(Network network) {}
    record Network(List<Station> stations) {}
    record Station(String id, String name, double latitude, double longitude,
                   int free_bikes, int empty_slots, String timestamp) {}
}
