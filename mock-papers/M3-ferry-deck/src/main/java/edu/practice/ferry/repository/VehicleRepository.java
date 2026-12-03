package edu.practice.ferry.repository;

import edu.practice.ferry.model.Car;
import edu.practice.ferry.model.Vehicle;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class VehicleRepository {
    private final Map<Long, Vehicle> vehicles = new ConcurrentHashMap<>();

    public VehicleRepository() {
        vehicles.put(1L, new Car(1, 450, 1320, 5, false));
        vehicles.put(2L, new Car(2, 520, 2150, 2, true));
        // TODO m3-2.1 (seed): after creating Lorry, add vehicles.put(3L, new Lorry(3, 1650, 18000, 3, true));
    }

    public Collection<Vehicle> all() { return List.copyOf(vehicles.values()); }
    public Vehicle find(long id) { return vehicles.get(id); }
    public boolean exists(long id) { return vehicles.containsKey(id); }
    public void save(Vehicle vehicle) { vehicles.put(vehicle.getId(), vehicle); }
    /** Removes the vehicle. Returns false if there was no vehicle with that ID. */
    public boolean delete(long id) { return vehicles.remove(id) != null; }
}
