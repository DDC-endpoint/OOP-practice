package edu.practice.ferry.service;

import edu.practice.ferry.exception.VehicleNotFoundException;
import edu.practice.ferry.model.LoadLine;
import edu.practice.ferry.model.LoadPlan;
import edu.practice.ferry.model.Lorry;
import edu.practice.ferry.model.NewLorry;
import edu.practice.ferry.model.Vehicle;
import edu.practice.ferry.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Service
public class LoadService {
    private final VehicleRepository repo;

    public LoadService(VehicleRepository repo) {
        this.repo = repo;
    }

    public Collection<Vehicle> all() {
        return repo.all();
    }

    public int deck(long id) {
        Vehicle v = repo.find(id);
        if (v == null) throw new VehicleNotFoundException(id);
        return v.deckCm();
    }

    public Vehicle addLorry(NewLorry body) {
        checkRange("id", body.getId(), 1, 10_000);
        checkRange("lengthCm", body.getLengthCm(), 300, 2_500);
        checkRange("weightKg", body.getWeightKg(), 1_000, 44_000);
        checkRange("axles", body.getAxles(), 2, 6);
        if (repo.exists(body.getId())) {
            throw new IllegalArgumentException("Vehicle ID already exists: " + body.getId());
        }
        Lorry lorry = new Lorry(body.getId(), body.getLengthCm(), body.getWeightKg(), body.getAxles(), body.isHazardousLoad());
        lorry.deckCm();                                           // compute before saving, so a bad lorry is never stored
        repo.save(lorry);
        return lorry;
    }

    public void remove(long id) {
        if (!repo.delete(id)) {
            throw new VehicleNotFoundException(id);
        }
    }

    public LoadPlan load(int deckCm, int maxWeightKg, boolean excludeHazardous) {
        if (deckCm <= 0) throw new IllegalArgumentException("deckCm must be positive, got " + deckCm);
        if (maxWeightKg <= 0) throw new IllegalArgumentException("maxWeightKg must be positive, got " + maxWeightKg);

        List<Vehicle> order = repo.all().stream()
                .filter(v -> !(excludeHazardous && v.hazardous()))
                .sorted(Comparator.comparingInt(Vehicle::priority).reversed()
                        .thenComparingInt(Vehicle::deckCm)
                        .thenComparingLong(Vehicle::getId))
                .toList();

        int deckLeft = deckCm;
        int weightLeft = maxWeightKg;
        List<LoadLine> selected = new ArrayList<>();
        List<Long> skipped = new ArrayList<>();
        for (Vehicle v : order) {
            int need = v.deckCm();
            if (need <= deckLeft && v.getWeightKg() <= weightLeft) {
                deckLeft -= need;
                weightLeft -= v.getWeightKg();
                selected.add(new LoadLine(v.getId(), v.getType(), v.priority(), need, v.getWeightKg()));
            } else {
                skipped.add(v.getId());
            }
        }
        return new LoadPlan(deckCm, deckCm - deckLeft, deckLeft, maxWeightKg, maxWeightKg - weightLeft, weightLeft,
                selected, skipped);
    }

    private static void checkRange(String field, long value, long min, long max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(field + " must be between " + min + " and " + max + ", got " + value);
        }
    }
}
