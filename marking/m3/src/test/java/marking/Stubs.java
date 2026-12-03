package marking;

import edu.practice.ferry.model.Vehicle;
import edu.practice.ferry.repository.VehicleRepository;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Test doubles so the Task 2/3/4 marks don't depend on your Task 1 arithmetic.
 * FixedVehicle is a third kind of vehicle with a deck length, priority and hazardous flag you choose:
 * code that only works for Car/Lorry by type-checking will fail on it.
 */
final class Stubs {

    private Stubs() { }

    public static final class FixedVehicle extends Vehicle {
        private final int deck;
        private final int prio;
        private final boolean hazmat;

        FixedVehicle(long id, int weightKg, int deck, int prio, boolean hazmat) {
            super(id, 100, weightKg);
            this.deck = deck;
            this.prio = prio;
            this.hazmat = hazmat;
        }

        FixedVehicle(long id, int weightKg, int deck, int prio) {
            this(id, weightKg, deck, prio, false);
        }

        @Override public int deckCm() { return deck; }
        @Override public int priority() { return prio; }
        @Override public boolean hazardous() { return hazmat; }
    }

    /** A repository holding exactly the vehicles you pass, iterated in insertion order (no seed). */
    static final class StubRepo extends VehicleRepository {
        private final Map<Long, Vehicle> map = new LinkedHashMap<>();

        StubRepo(Vehicle... vehicles) {
            for (Vehicle v : vehicles) map.put(v.getId(), v);
        }

        @Override public Collection<Vehicle> all() { return List.copyOf(map.values()); }
        @Override public Vehicle find(long id) { return map.get(id); }
        @Override public boolean exists(long id) { return map.containsKey(id); }
        @Override public void save(Vehicle vehicle) { map.put(vehicle.getId(), vehicle); }
        @Override public boolean delete(long id) { return map.remove(id) != null; }
    }
}
