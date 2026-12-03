package edu.practice.festival.repository;

import edu.practice.festival.model.Act;
import edu.practice.festival.model.BandAct;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ActRepository {
    private final Map<Long, Act> acts = new ConcurrentHashMap<>();

    public ActRepository() {
        acts.put(1L, new BandAct(1, 50, 4, 2, false));
        acts.put(2L, new BandAct(2, 90, 6, 4, true));
        // TODO m2-2.1: after creating DjSet, add new DjSet(3, 45, 2, 2, true) here (and its import).
    }

    public Collection<Act> all() { return List.copyOf(acts.values()); }
    public Act find(long id) { return acts.get(id); }
    public boolean exists(long id) { return acts.containsKey(id); }
    public void save(Act act) { acts.put(act.getId(), act); }
}
