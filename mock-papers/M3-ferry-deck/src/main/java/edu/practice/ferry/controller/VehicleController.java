package edu.practice.ferry.controller;

import edu.practice.ferry.model.DeckResponse;
import edu.practice.ferry.model.LoadPlan;
import edu.practice.ferry.model.NewLorry;
import edu.practice.ferry.model.Vehicle;
import edu.practice.ferry.service.LoadService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {
    private final LoadService service;

    public VehicleController(LoadService service) {
        this.service = service;
    }

    @GetMapping
    public Collection<Vehicle> list() {
        return service.all();
    }

    @GetMapping("/{id}/deck")
    public DeckResponse deck(@PathVariable long id) {
        return new DeckResponse(service.deck(id));
    }

    @PostMapping("/lorry")
    public ResponseEntity<Vehicle> addLorry(@RequestBody NewLorry body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addLorry(body));
    }

    @GetMapping("/load")
    public LoadPlan load(@RequestParam int deckCm, @RequestParam int maxWeightKg,
                         @RequestParam(defaultValue = "false") boolean excludeHazardous) {
        return service.load(deckCm, maxWeightKg, excludeHazardous);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable long id) {
        service.remove(id);
        return ResponseEntity.noContent().build();
    }
}
