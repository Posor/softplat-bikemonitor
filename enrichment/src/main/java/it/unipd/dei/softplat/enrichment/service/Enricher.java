package it.unipd.dei.softplat.enrichment.service;

import it.unipd.dei.softplat.common.EnrichedStation;
import it.unipd.dei.softplat.common.StationReading;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Computes the indicators that are NOT present in the raw API data. */
@Service
public class Enricher {

    // last seen free_bikes per station, to compute the delta.
    // Demo-grade (in memory); a production version would read the previous reading from MongoDB.
    private final Map<String, Integer> lastFreeBikes = new ConcurrentHashMap<>();

    public EnrichedStation enrich(StationReading r) {
        int total = r.freeBikes() + r.emptySlots();
        double fillRate = total == 0 ? 0.0 : (double) r.freeBikes() / total;
        String saturation = fillRate < 0.10 ? "EMPTY" : (fillRate > 0.90 ? "FULL" : "NORMAL");

        Integer previous = lastFreeBikes.put(r.stationId(), r.freeBikes());
        int delta = previous == null ? 0 : r.freeBikes() - previous;
        boolean highDemand = delta <= -5;   // a sharp drop in available bikes

        // simple urgency score: emptier and busier stations first (tune later)
        double priority = (1.0 - fillRate) + (highDemand ? 0.5 : 0.0);

        String area = resolveArea(r.latitude(), r.longitude());

        return new EnrichedStation(
                r.stationId(), r.network(), r.name(),
                r.latitude(), r.longitude(),
                r.freeBikes(), r.emptySlots(),
                round(fillRate), saturation,
                delta, highDemand, round(priority),
                area, r.weather(), r.timestamp());
    }

    private String resolveArea(double latitude, double longitude) {
        // TODO: map the coordinates to a neighbourhood / zone (geo join)
        return "unknown";
    }

    private static double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
