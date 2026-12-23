package it.unipd.dei.softplat.gateway.web;

import it.unipd.dei.softplat.gateway.elastic.StationDocument;
import it.unipd.dei.softplat.gateway.elastic.StationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(value = "/api/stations", produces = "application/json")
public class StationController {

    private final StationRepository repo;

    public StationController(StationRepository repo) {
        this.repo = repo;
    }

    // GET /api/stations
    // GET /api/stations?status=EMPTY
    // GET /api/stations?area=Centro
    // GET /api/stations?name=Duomo
    @GetMapping
    public List<StationDocument> search(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String name) {
        if (status != null) return repo.findBySaturation(status);
        if (area != null) return repo.findByArea(area);
        if (name != null) return repo.findByNameContaining(name);
        List<StationDocument> all = new ArrayList<>();
        repo.findAll().forEach(all::add);
        return all;
    }

    // GET /api/stations/{id}
    @GetMapping("/{id}")
    public ResponseEntity<StationDocument> byId(@PathVariable String id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
