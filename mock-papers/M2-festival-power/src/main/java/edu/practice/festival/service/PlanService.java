package edu.practice.festival.service;

import edu.practice.festival.exception.ActNotFoundException;
import edu.practice.festival.model.Act;
import edu.practice.festival.model.NewDjSet;
import edu.practice.festival.model.PlanLine;
import edu.practice.festival.model.StagePlan;
import edu.practice.festival.repository.ActRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Service
public class PlanService {
    private final ActRepository repo;

    public PlanService(ActRepository repo) {
        this.repo = repo;
    }

    public Collection<Act> all() {
        return repo.all();
    }

    public int power(long id) {
        // TODO m2-3.1: return the powerUnits() of the act with this ID; an unknown ID throws ActNotFoundException.
        throw new UnsupportedOperationException("m2: Task 3.1 power");
    }

    public Act addDj(NewDjSet body) {
        // TODO m2-3.2: validate id 1-10,000, durationMin 10-240, crew 0-50, decks 1-8 and reject a duplicate ID
        // (IllegalArgumentException for all of them); create the DjSet, compute its power, save it and return it.
        throw new UnsupportedOperationException("m2: Task 3.2 addDj");
    }

    public StagePlan plan(int budget, int maxSlots, int minPriority) {
        // TODO m2-3.3: reject budget <= 0, maxSlots < 1, or minPriority outside 0-5 (IllegalArgumentException).
        // TODO m2-2.3: keep acts with priority() >= minPriority; sort priority DESC, powerUnits ASC, ID ASC;
        // walk the whole list and select an act if it fits the remaining budget AND fewer than maxSlots are selected,
        // otherwise add its ID to skipped. Build a PlanLine per selected act. No concrete type checks.
        throw new UnsupportedOperationException("m2: Task 2.3 plan");
    }
    // You may add private helper methods.
}
