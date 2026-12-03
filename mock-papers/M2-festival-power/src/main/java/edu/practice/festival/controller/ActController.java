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

    @GetMapping("/{id}/power")
    public PowerReading power(@PathVariable long id) {
        return new PowerReading(service.power(id));
    }

    @PostMapping("/dj")
    @ResponseStatus(HttpStatus.CREATED)
    public Act addDj(@RequestBody NewDjSet body) {
        return service.addDj(body);
    }

    @GetMapping("/plan")
    public StagePlan plan(@RequestParam int budget,
                          @RequestParam(defaultValue = "3") int maxSlots,
                          @RequestParam(defaultValue = "0") int minPriority) {
        return service.plan(budget, maxSlots, minPriority);
    }
}
