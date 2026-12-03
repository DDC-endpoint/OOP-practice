package edu.practice.festival.service;

import edu.practice.festival.exception.ActNotFoundException;
import edu.practice.festival.model.Act;
import edu.practice.festival.model.DjSet;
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
        Act act = repo.find(id);
        if (act == null) throw new ActNotFoundException(id);
        return act.powerUnits();
    }

    public Act addDj(NewDjSet body) {
        checkRange("id", body.getId(), 1, 10_000);
        checkRange("durationMin", body.getDurationMin(), 10, 240);
        checkRange("crew", body.getCrew(), 0, 50);
        checkRange("decks", body.getDecks(), 1, 8);
        if (repo.exists(body.getId())) {
            throw new IllegalArgumentException("Act id already exists: " + body.getId());
        }
        DjSet dj = new DjSet(body.getId(), body.getDurationMin(), body.getCrew(), body.getDecks(), body.isEncore());
        dj.powerUnits();   // compute the power before saving: an impossible value fails here, not later
        repo.save(dj);
        return dj;
    }

    public StagePlan plan(int budget, int maxSlots, int minPriority) {
        if (budget <= 0) throw new IllegalArgumentException("budget must be positive");
        if (maxSlots < 1) throw new IllegalArgumentException("maxSlots must be at least 1");
        if (minPriority < 0 || minPriority > 5) throw new IllegalArgumentException("minPriority must be 0-5");

        List<Act> eligible = new ArrayList<>();
        for (Act act : repo.all()) {
            if (act.priority() >= minPriority) eligible.add(act);
        }
        eligible.sort(Comparator.comparingInt(Act::priority).reversed()
                .thenComparingInt(Act::powerUnits)
                .thenComparingLong(Act::getId));

        List<PlanLine> selected = new ArrayList<>();
        List<Long> skipped = new ArrayList<>();
        int remaining = budget;
        for (Act act : eligible) {
            int power = act.powerUnits();
            if (power <= remaining && selected.size() < maxSlots) {
                selected.add(new PlanLine(act.getId(), act.getType(), act.priority(), power));
                remaining -= power;
            } else {
                skipped.add(act.getId());
            }
        }
        return new StagePlan(budget, budget - remaining, remaining, selected, skipped);
    }

    private static void checkRange(String field, long value, long min, long max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(field + " must be " + min + "-" + max + " (was " + value + ")");
        }
    }
}
