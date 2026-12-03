package marking;

import edu.practice.toolhire.dto.HireReport;
import edu.practice.toolhire.dto.Quote;
import edu.practice.toolhire.model.Hire;
import edu.practice.toolhire.repo.HireRepository;
import edu.practice.toolhire.service.HireService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M4 Task 2 – Create PowerToolHire and build the hire report [22 marks].
 * Paper: PowerToolHire 3 (4 days, 900 p, 1,800 W) -> 4,200 p, risk 3; PowerToolHire 4 (2 days, 1,200 p, 750 W) -> 2,700 p, risk 2.
 *        report(1) -> hires [3,1,4,2], total 11,650, highestCostId 3, countByRisk {1=2, 2=1, 3=1}.
 * PowerToolHire is a class YOU create, so it is reached through Reflect.
 */
class Task2Test {

    static final String POWER = "edu.practice.toolhire.model.PowerToolHire";
    static final String SERVICE_SRC = "src/main/java/edu/practice/toolhire/service/HireService.java";

    static Hire power(long id, String ref, int days, int dailyRatePence, int wattage) {
        Object o = Reflect.construct(POWER, id, ref, days, dailyRatePence, wattage);
        assertTrue(o instanceof Hire, "PowerToolHire must extend Hire");
        return (Hire) o;
    }

    static int cost(int days, int dailyRatePence, int wattage) {
        return power(9, "P-9", days, dailyRatePence, wattage).costPence();
    }

    static void assertRejected(int days, int dailyRatePence, int wattage, String what) {
        assertThrows(IllegalArgumentException.class,
                () -> power(9, "P-9", days, dailyRatePence, wattage).costPence(),
                what + " must throw IllegalArgumentException");
    }

    // ---- 7 marks: PowerToolHire extends Hire; (long, String, int days, int dailyRatePence, int wattage); getters ----

    @Test
    void t2_powerToolHireExtendsHire_m2() {
        Class<?> c = Reflect.require(POWER);
        assertTrue(Reflect.extendsClass(c, Hire.class), "PowerToolHire must extend Hire");
        assertFalse(Modifier.isAbstract(c.getModifiers()), "PowerToolHire must be a concrete class");
    }

    @Test
    void t2_powerConstructorChainsToHire_m2() {
        Hire p = power(3, "TS-103", 4, 900, 1800);
        assertEquals(3L, p.getId());
        assertEquals("TS-103", p.getReference());
        assertEquals(4, p.getDays());
        Hire other = power(61, "PX-61", 17, 5, 3);
        assertEquals(61L, other.getId());
        assertEquals("PX-61", other.getReference());
        assertEquals(17, other.getDays());
    }

    @Test
    void t2_powerFinalFieldsAndGetters_m3() {
        Class<?> c = Reflect.require(POWER);
        for (String name : new String[]{"dailyRatePence", "wattage"}) {
            Field field;
            try {
                field = c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                fail("Declare a field 'private final int " + name + "' in PowerToolHire");
                return;
            }
            assertEquals(int.class, field.getType(), name + " type");
            assertTrue(Modifier.isFinal(field.getModifiers()), name + " must be final");
            assertTrue(Modifier.isPrivate(field.getModifiers()), name + " must be private");
        }
        Hire p = power(3, "TS-103", 4, 900, 1800);
        assertEquals(900, Reflect.call(p, "getDailyRatePence"));
        assertEquals(1800, Reflect.call(p, "getWattage"));
        Hire other = power(4, "TS-104", 2, 1200, 750);
        assertEquals(1200, Reflect.call(other, "getDailyRatePence"));
        assertEquals(750, Reflect.call(other, "getWattage"));
    }

    // ---- 7 marks: costPence() = rate x days + 150 per started 500 W; risk 3 above 1,500 W else 2; validation ----

    @Test
    void t2_powerCostPaperExamples_m2() {
        assertEquals(4200, power(3, "TS-103", 4, 900, 1800).costPence(), "paper: 4 x 900 + 4 blocks x 150");
        assertEquals(2700, power(4, "TS-104", 2, 1200, 750).costPence(), "paper: 2 x 1,200 + 2 blocks x 150");
    }

    @Test
    void t2_powerCostRoundsUpStartedWattBlocks_m2() {
        assertEquals(250, cost(1, 100, 500), "exactly 500 W is one block");
        assertEquals(400, cost(1, 100, 501), "501 W starts a second block");
        assertEquals(250, cost(1, 100, 1), "1 W is one started block");
        assertEquals(930, cost(3, 10, 2600), "3 x 10 + 6 blocks x 150");
        assertEquals(10_300, cost(20, 500, 1000), "20 x 500 + 2 x 150 (the watt fee is charged once, not per day)");
    }

    @Test
    void t2_powerRiskDependsOnWattage_m1() {
        assertEquals(3, power(3, "TS-103", 4, 900, 1800).riskLevel());
        assertEquals(2, power(4, "TS-104", 2, 1200, 750).riskLevel());
        assertEquals(2, power(5, "P-5", 1, 1, 1500).riskLevel(), "exactly 1,500 W is not ABOVE 1,500");
        assertEquals(3, power(6, "P-6", 1, 1, 1501).riskLevel());
    }

    @Test
    void t2_powerRejectsInvalidValuesAndOverflow_m2() {
        assertRejected(0, 900, 1800, "days 0");
        assertRejected(4, 0, 1800, "dailyRatePence 0");
        assertRejected(4, 900, 0, "wattage 0");
        assertRejected(4, 900, -5, "wattage -5");
        assertRejected(Integer.MAX_VALUE, 2, 500, "a cost above Integer.MAX_VALUE");
        // MAX wattage = 4,294,968 blocks x 150 = 644,245,200; this rate lands exactly on Integer.MAX_VALUE.
        assertEquals(Integer.MAX_VALUE, cost(1, 1_503_238_447, Integer.MAX_VALUE), "exactly Integer.MAX_VALUE still fits");
        assertRejected(1, 1_503_238_448, Integer.MAX_VALUE, "one penny over Integer.MAX_VALUE");
    }

    // ---- 8 marks: HireService.report(minRisk) ----

    @Test
    void t2_reportPaperExample_m2() {
        HireReport r = new HireService(new HireRepository()).report(1);
        assertEquals(List.of(3L, 1L, 4L, 2L), ids(r.hires()),
                "paper: [3,1,4,2]. Seed PowerToolHire 3 and 4 in HireRepository after Task 2");
        assertEquals(List.of(4200, 2800, 2700, 1950), r.hires().stream().map(Quote::costPence).toList());
        assertEquals(1, r.minRisk());
        assertEquals(4, r.count());
        assertEquals(11_650L, r.totalPence());
        assertEquals(3L, r.highestCostId());
        assertEquals(Map.of(1, 2, 2, 1, 3, 1), r.countByRisk());
    }

    @Test
    void t2_reportSortsCostDescThenIdAsc_m2() {
        // Inserted out of order. Same cost -> lower ID first.
        HireReport r = new HireService(new Stubs.StubRepo(
                new Stubs.FixedHire(30, "A-30", 1, 500, 1),
                new Stubs.FixedHire(7, "B-7", 1, 500, 1),
                new Stubs.FixedHire(12, "C-12", 1, 200, 2),
                new Stubs.FixedHire(50, "D-50", 1, 900, 3),
                new Stubs.FixedHire(2, "E-2", 1, 100, 1),
                new Stubs.FixedHire(41, "F-41", 1, 900, 2))).report(1);
        assertEquals(List.of(41L, 50L, 7L, 30L, 12L, 2L), ids(r.hires()), "costPence DESC, then ID ASC");
        assertEquals(3100L, r.totalPence());
        assertEquals(6, r.count());
        assertEquals(41L, r.highestCostId());
        assertEquals(Map.of(1, 3, 2, 2, 3, 1), r.countByRisk());
        assertEquals(List.of(1, 2, 3), new ArrayList<>(r.countByRisk().keySet()), "countByRisk keys in ascending order");
    }

    @Test
    void t2_reportFiltersByMinimumRisk_m2() {
        HireService s = new HireService(new Stubs.StubRepo(
                new Stubs.FixedHire(30, "A-30", 1, 500, 1),
                new Stubs.FixedHire(12, "C-12", 1, 200, 2),
                new Stubs.FixedHire(50, "D-50", 1, 900, 3),
                new Stubs.FixedHire(41, "F-41", 1, 900, 2)));
        HireReport two = s.report(2);
        assertEquals(List.of(41L, 50L, 12L), ids(two.hires()), "risk >= 2 only");
        assertEquals(2, two.minRisk());
        assertEquals(3, two.count());
        assertEquals(2000L, two.totalPence());
        assertEquals(Map.of(2, 2, 3, 1), two.countByRisk());
        HireReport three = s.report(3);
        assertEquals(List.of(50L), ids(three.hires()));
        assertEquals(900L, three.totalPence());
        assertEquals(50L, three.highestCostId());
    }

    @Test
    void t2_reportIsPolymorphicAndHandlesNoMatches_m2() {
        // FixedHire is a third subclass: only calls through the Hire reference cost all three correctly.
        HireService s = new HireService(new Stubs.StubRepo(
                new Stubs.FixedHire(10, "F-10", 2, 200, 1),
                power(11, "P-11", 1, 100, 500),
                new Stubs.FixedHire(12, "F-12", 5, 999, 3)));
        HireReport r = s.report(1);
        assertEquals(List.of(12L, 11L, 10L), ids(r.hires()));
        assertEquals(List.of(999, 250, 200), r.hires().stream().map(Quote::costPence).toList(), "P-11 = 1 x 100 + 150");
        assertEquals(List.of(3, 2, 1), r.hires().stream().map(Quote::riskLevel).toList());
        assertEquals("P-11", r.hires().get(1).reference());
        assertEquals(1, r.hires().get(1).days());
        HireReport none = new HireService(new Stubs.StubRepo(new Stubs.FixedHire(1, "L-1", 1, 10, 1))).report(3);
        assertEquals(0, none.count());
        assertEquals(0L, none.totalPence());
        assertNull(none.highestCostId(), "highestCostId is null when no hire qualifies");
        assertTrue(none.hires().isEmpty());
        assertTrue(none.countByRisk().isEmpty());
        SourceScan.assertNoTypeChecks(SERVICE_SRC, "HandToolHire", "PowerToolHire");
    }

    static List<Long> ids(List<Quote> quotes) {
        return quotes.stream().map(Quote::id).toList();
    }
}
