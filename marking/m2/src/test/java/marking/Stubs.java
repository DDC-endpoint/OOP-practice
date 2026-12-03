package marking;

import edu.practice.festival.model.Act;
import edu.practice.festival.repository.ActRepository;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Test doubles so the Task 2/3/4 marks don't depend on your Task 1 arithmetic.
 * FixedAct is a third kind of act with a power and priority you choose: code that only
 * works for BandAct/DjSet by type-checking will fail on it.
 */
final class Stubs {

    private Stubs() { }

    public static final class FixedAct extends Act {
        private final int power;
        private final int prio;

        FixedAct(long id, int power, int prio) {
            super(id, 30, 1);
            this.power = power;
            this.prio = prio;
        }

        @Override public int powerUnits() { return power; }
        @Override public int priority() { return prio; }
    }

    /** A repository holding exactly the acts you pass, iterated in insertion order (no seed). */
    static final class StubRepo extends ActRepository {
        private final Map<Long, Act> map = new LinkedHashMap<>();

        StubRepo(Act... acts) {
            for (Act a : acts) map.put(a.getId(), a);
        }

        @Override public Collection<Act> all() { return List.copyOf(map.values()); }
        @Override public Act find(long id) { return map.get(id); }
        @Override public boolean exists(long id) { return map.containsKey(id); }
        @Override public void save(Act act) { map.put(act.getId(), act); }
    }
}
