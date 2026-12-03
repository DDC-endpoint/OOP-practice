package edu.practice.ferry.service;

import edu.practice.ferry.exception.VehicleNotFoundException;
import edu.practice.ferry.model.LoadLine;
import edu.practice.ferry.model.LoadPlan;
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
        // TODO m3-3.1: return the deckCm() of the vehicle with this ID; an unknown ID -> VehicleNotFoundException.
        throw new UnsupportedOperationException("m3: Task 3.1 deck");
    }

    public Vehicle addLorry(NewLorry body) {
        // TODO m3-3.2: validate id 1-10,000, lengthCm 300-2,500, weightKg 1,000-44,000, axles 2-6 (inclusive) and
        // reject a duplicate ID, all with IllegalArgumentException. Then create the Lorry, save it and return it.
        throw new UnsupportedOperationException("m3: Task 3.2 addLorry");
    }

    public void remove(long id) {
        // TODO m3-3.1: delete the vehicle with this ID; an unknown ID -> VehicleNotFoundException.
        throw new UnsupportedOperationException("m3: Task 3.1 remove");
    }

    public LoadPlan load(int deckCm, int maxWeightKg, boolean excludeHazardous) {
        // TODO m3-3.3: reject deckCm <= 0 or maxWeightKg <= 0 with IllegalArgumentException.
        // TODO m3-2.3: if excludeHazardous, drop vehicles whose hazardous() is true (they go in neither list).
        // Sort priority DESC, deckCm ASC, ID ASC. Walk the whole list: select a vehicle only if it fits BOTH the remaining
        // deck and the remaining weight, otherwise add its ID to skipped. No concrete type checks.
        throw new UnsupportedOperationException("m3: Task 2.3 load");
    }

    // You may add private helper methods.
}
