package edu.practice.festival.controller;

import edu.practice.festival.model.Act;
import edu.practice.festival.model.NewDjSet;
import edu.practice.festival.model.PowerReading;
import edu.practice.festival.model.StagePlan;
import edu.practice.festival.service.PlanService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@RequestMapping("/acts")
public class ActController {
    private final PlanService service;

    public ActController(PlanService service) {
        this.service = service;
    }

    @GetMapping
    public Collection<Act> list() {
        return service.all();
    }

    // TODO m2-4.1: GET /acts/{id}/power -> {"powerUnits":n} (wrap the service result in a PowerReading).
    // TODO m2-4.2: POST /acts/dj with a NewDjSet JSON body -> HTTP 201 Created with the created DjSet.
    // TODO m2-4.3: GET /acts/plan?budget=...&maxSlots=...&minPriority=... -> StagePlan;
    //              budget is required, maxSlots defaults to 3 and minPriority defaults to 0.
    // Delegate all logic to PlanService.
}
