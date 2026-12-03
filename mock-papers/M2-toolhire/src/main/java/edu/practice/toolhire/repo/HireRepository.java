package edu.practice.toolhire.repo;

import edu.practice.toolhire.model.*;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class HireRepository {
  private final Map<Long, Hire> hires = new ConcurrentHashMap<>();

  public HireRepository() {
    hires.put(1L, new HandToolHire(1, "TS-101", 9, 400));
    hires.put(2L, new HandToolHire(2, "TS-102", 3, 650));
    // TODO after Task 2: add new PowerToolHire(3,"TS-103",4,900,1800) and new PowerToolHire(4,"TS-104",2,1200,750).
  }

  public Collection<Hire> all() {
    return List.copyOf(hires.values());
  }

  public Hire find(long id) {
    return hires.get(id);
  }

  public boolean exists(long id) {
    return hires.containsKey(id);
  }

  public void save(Hire hire) {
    hires.put(hire.getId(), hire);
  }

  /** Removes the hire and returns it, or returns null if there was no hire with that ID. */
  public Hire delete(long id) {
    return hires.remove(id);
  }
}
