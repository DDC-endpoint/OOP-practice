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

    // TODO m3-4.1: GET /vehicles/{id}/deck -> a DeckResponse, e.g. {"deckCm":540}.
    // TODO m3-4.2: POST /vehicles/lorry with a NewLorry JSON body -> HTTP 201 Created with the created Lorry.
    // TODO m3-4.3: GET /vehicles/load?deckCm=...&maxWeightKg=...&excludeHazardous=... -> the LoadPlan;
    //              excludeHazardous defaults to false.
    // TODO m3-4.4: DELETE /vehicles/{id} -> HTTP 204 No Content (an unknown ID gives 404 through your handler).
    // Keep every handler thin: delegate all logic to LoadService.
}
