package marking;

import edu.practice.toolhire.model.Hire;
import edu.practice.toolhire.repo.HireRepository;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Test doubles so the Task 2/3/4 marks don't depend on your Task 1 arithmetic.
 * FixedHire is a third kind of hire with a cost and risk level you choose: code that only
 * works for HandToolHire/PowerToolHire by type-checking will fail on it.
 */
final class Stubs {

    private Stubs() { }

    public static final class FixedHire extends Hire {
        private final int cost;
        private final int risk;

        FixedHire(long id, String reference, int days, int cost, int risk) {
            super(id, reference, days);
            this.cost = cost;
            this.risk = risk;
        }

        @Override public int costPence() { return cost; }
        @Override public int riskLevel() { return risk; }
    }

    /** A repository holding exactly the hires you pass, iterated in insertion order (no seed). */
    static final class StubRepo extends HireRepository {
        private final Map<Long, Hire> map = new LinkedHashMap<>();

        StubRepo(Hire... hires) {
            for (Hire h : hires) map.put(h.getId(), h);
        }

        @Override public Collection<Hire> all() { return List.copyOf(map.values()); }
        @Override public Hire find(long id) { return map.get(id); }
        @Override public boolean exists(long id) { return map.containsKey(id); }
        @Override public void save(Hire hire) { map.put(hire.getId(), hire); }
        @Override public Hire delete(long id) { return map.remove(id); }
    }
}
