package it.unipd.dei.softplat.ingestion.client;

import it.unipd.dei.softplat.common.StationReading;
import it.unipd.dei.softplat.common.Weather;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Fetches the live station state from the CityBikes API (no API key). */
@Component
public class CityBikesClient {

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
                    parse(s.timestamp()),
                    weather));
        }
        return out;
    }

    private static Instant parse(String ts) {
        if (ts == null) return Instant.now();
        try {
            return Instant.parse(ts);
        } catch (Exception e) {
            return Instant.now();
        }
    }

    // minimal mapping of the CityBikes JSON (unknown fields such as "extra" are ignored)
    record NetworkResponse(Network network) {}
    record Network(List<Station> stations) {}
    record Station(String id, String name, double latitude, double longitude,
                   int free_bikes, int empty_slots, String timestamp) {}
}
