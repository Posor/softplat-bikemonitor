package it.unipd.dei.softplat.gateway.web;

import it.unipd.dei.softplat.gateway.elastic.StationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/stats", produces = "application/json")
public class StatsController {

    private final StationRepository repo;

    public StatsController(StationRepository repo) {
        this.repo = repo;
    }

    // GET /api/stats/saturation -> count of stations per saturation tag.
    // TODO: replace with a real Elasticsearch terms aggregation (ElasticsearchOperations)
    //       and add more aggregations (average fill rate per area, dry vs rainy usage, ...).
    @GetMapping("/saturation")
    public Map<String, Long> bySaturation() {
        Map<String, Long> counts = new LinkedHashMap<>();
        repo.findAll().forEach(s ->
                counts.merge(s.getSaturation() == null ? "UNKNOWN" : s.getSaturation(), 1L, Long::sum));
        return counts;
    }
}
