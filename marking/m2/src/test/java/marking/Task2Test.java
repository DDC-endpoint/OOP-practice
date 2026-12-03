package marking;

import edu.practice.festival.model.Act;
import edu.practice.festival.model.PlanLine;
import edu.practice.festival.model.StagePlan;
import edu.practice.festival.repository.ActRepository;
import edu.practice.festival.service.PlanService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M2 Task 2 – Create DjSet and plan the stage [22 marks].
 * Paper: DjSet 3 (45 min, crew 2, 2 decks, encore) -> 2 x 5 + 5 x 2 + 2 = 22, priority 5;
 *        DjSet 4 (30 min, crew 1, 1 deck) -> 2 x 3 + 5 x 1 + 1 = 12, priority 2.
 *        plan(60, 3, 0) -> selected [3,1], skipped [2], 50 used, 10 left.
 *        plan(100, 2, 0) -> selected [3,2], skipped [1] (slot cap), 70 used, 30 left.
 * DjSet is a class YOU create, so it is reached through Reflect.
 */
class Task2Test {

    static final String DJ = "edu.practice.festival.model.DjSet";
    static final String SERVICE_SRC = "src/main/java/edu/practice/festival/service/PlanService.java";

    static Act dj(long id, int durationMin, int crew, int decks, boolean encore) {
        Object o = Reflect.construct(DJ, id, durationMin, crew, decks, encore);
        assertTrue(o instanceof Act, "DjSet must extend Act");
        return (Act) o;
    }

    static int power(int durationMin, int crew, int decks) {
        return dj(9, durationMin, crew, decks, false).powerUnits();
    }

    static void assertOverflowRejected(Executable call, String what) {
        Throwable t = assertThrows(Throwable.class, call, what + " must not return a wrapped-around int");
        assertTrue(t instanceof ArithmeticException || t instanceof IllegalArgumentException,
                what + " must throw ArithmeticException (Math.toIntExact), got " + t);
    }

    // ---- 2.1 [7 marks]: DjSet extends Act; (long id, int durationMin, int crew, int decks, boolean encore); getters ----

    @Test
    void t2_djSetExtendsAct_m2() {
        Class<?> c = Reflect.require(DJ);
        assertTrue(Reflect.extendsClass(c, Act.class), "DjSet must extend Act");
        assertFalse(Modifier.isAbstract(c.getModifiers()), "DjSet must be a concrete class");
    }

    @Test
    void t2_djConstructorChainsToAct_m2() {
        Act d = dj(3, 45, 2, 2, true);
        assertEquals(3L, d.getId());
        assertEquals(45, d.getDurationMin());
        assertEquals(2, d.getCrew());
        Act other = dj(812, 137, 19, 6, false);
        assertEquals(812L, other.getId());
        assertEquals(137, other.getDurationMin());
        assertEquals(19, other.getCrew());
        assertEquals("DjSet", other.getType());
    }

    @Test
    void t2_djPrivateFinalFieldsAndGetters_m3() {
        Class<?> c = Reflect.require(DJ);
        for (String[] f : new String[][]{{"decks", "int"}, {"encore", "boolean"}}) {
            Field field;
            try {
                field = c.getDeclaredField(f[0]);
            } catch (NoSuchFieldException e) {
                fail("Declare a field 'private final " + f[1] + " " + f[0] + "' in DjSet");
                return;
            }
            assertEquals(f[1], field.getType().getName(), f[0] + " type");
            assertTrue(Modifier.isFinal(field.getModifiers()), f[0] + " must be final");
            assertTrue(Modifier.isPrivate(field.getModifiers()), f[0] + " must be private");
        }
        Act d = dj(3, 45, 2, 2, true);
        assertEquals(2, Reflect.call(d, "getDecks"));
        assertEquals(true, Reflect.call(d, "isEncore"));
        Act other = dj(4, 30, 1, 7, false);
        assertEquals(7, Reflect.call(other, "getDecks"));
        assertEquals(false, Reflect.call(other, "isEncore"));
    }

    // ---- 2.2 [7 marks]: powerUnits() = 2 x ceil(durationMin / 10) + 5 x decks + crew; priority 5 encore / 2 ----

    @Test
    void t2_djPowerPaperExamples_m2() {
        assertEquals(22, dj(3, 45, 2, 2, true).powerUnits(), "paper: 45 min = 5 started blocks -> 2 x 5 + 5 x 2 + 2");
        assertEquals(12, dj(4, 30, 1, 1, false).powerUnits(), "paper: 30 min = exactly 3 blocks -> 2 x 3 + 5 x 1 + 1");
    }

    @Test
    void t2_djPowerRoundsUpStartedTenMinuteBlocks_m2() {
        assertEquals(7, power(1, 0, 1), "1 min is one started block: 2 + 5");
        assertEquals(7, power(10, 0, 1), "exactly 10 min is one block");
        assertEquals(9, power(11, 0, 1), "11 min starts a second block: 4 + 5");
        assertEquals(43, power(95, 3, 4), "95 min = 10 started blocks -> 20 + 20 + 3");
        assertEquals(138, power(240, 50, 8), "the largest valid set: 48 + 40 + 50");
    }

    @Test
    void t2_djPriorityDependsOnEncore_m2() {
        assertEquals(5, dj(3, 45, 2, 2, true).priority());
        assertEquals(2, dj(4, 30, 1, 1, false).priority());
        assertEquals(5, dj(15, 200, 0, 8, true).priority());
        assertEquals(2, dj(16, 10, 40, 1, false).priority());
    }

    @Test
    void t2_djPowerIsSafeNearIntMax_m1() {
        assertEquals(429_496_730, power(Integer.MAX_VALUE, 0, 0), "2 x 214,748,365 started blocks (no int overflow in the ceiling)");
        // 2 x 1 + 5 x 429,496,729 + 0 lands exactly on Integer.MAX_VALUE.
        assertEquals(Integer.MAX_VALUE, power(10, 0, 429_496_729), "exactly Integer.MAX_VALUE still fits");
        assertOverflowRejected(() -> power(10, 1, 429_496_729), "one unit over Integer.MAX_VALUE");
    }

    // ---- 2.3 [8 marks]: PlanService.plan(budget, maxSlots, minPriority) ----

    @Test
    void t2_planPaperExamples_m2() {
        PlanService s = new PlanService(new ActRepository());
        StagePlan p = s.plan(60, 3, 0);
        assertEquals(List.of(3L, 1L), ids(p.getSelected()),
                "paper: selected [3,1]. Seed DjSet 3 in ActRepository after Task 2");
        assertEquals(List.of(2L), p.getSkipped(), "paper: act 2 (48) does not fit the 38 left");
        assertEquals(60, p.getBudget());
        assertEquals(50, p.getPowerUsed());
        assertEquals(10, p.getPowerRemaining());
        assertEquals(List.of("DjSet", "BandAct"), p.getSelected().stream().map(PlanLine::getType).toList());
        assertEquals(List.of(5, 1), p.getSelected().stream().map(PlanLine::getPriority).toList());
        assertEquals(List.of(22, 28), p.getSelected().stream().map(PlanLine::getPowerUnits).toList());
        StagePlan capped = s.plan(100, 2, 0);
        assertEquals(List.of(3L, 2L), ids(capped.getSelected()));
        assertEquals(List.of(1L), capped.getSkipped(), "paper: act 1 fits the 30 left but both slots are taken");
        assertEquals(70, capped.getPowerUsed());
        assertEquals(30, capped.getPowerRemaining());
    }

    @Test
    void t2_planSortsPriorityDescPowerAscIdAsc_m2() {
        // Inserted out of order. Same priority -> lower power first; same priority and power -> lower ID first.
        PlanService s = new PlanService(new Stubs.StubRepo(
                new Stubs.FixedAct(30, 50, 1),
                new Stubs.FixedAct(7, 50, 1),
                new Stubs.FixedAct(12, 20, 1),
                new Stubs.FixedAct(50, 90, 4),
                new Stubs.FixedAct(2, 10, 2),
                new Stubs.FixedAct(41, 5, 2)));
        StagePlan p = s.plan(10_000, 10, 0);
        assertEquals(List.of(50L, 41L, 2L, 12L, 7L, 30L), ids(p.getSelected()), "priority DESC, then powerUnits ASC, then ID ASC");
        assertEquals(List.of(90, 5, 10, 20, 50, 50), p.getSelected().stream().map(PlanLine::getPowerUnits).toList());
        assertEquals(List.of(), p.getSkipped());
        assertEquals(225, p.getPowerUsed());
        assertEquals(9775, p.getPowerRemaining());
    }

    @Test
    void t2_planSkipsOnBudgetAndSlotCapButKeepsGoing_m2() {
        // sorted order: 1 (p3, 60), 3 (p2, 30), 2 (p2, 50), 4 (p1, 10), 5 (p1, 20)
        PlanService s = new PlanService(new Stubs.StubRepo(
                new Stubs.FixedAct(5, 20, 1),
                new Stubs.FixedAct(2, 50, 2),
                new Stubs.FixedAct(4, 10, 1),
                new Stubs.FixedAct(1, 60, 3),
                new Stubs.FixedAct(3, 30, 2)));
        StagePlan budget = s.plan(100, 5, 0);
        assertEquals(List.of(1L, 3L, 4L), ids(budget.getSelected()), "2 does not fit after 1 and 3, but 4 still does (exact fit allowed)");
        assertEquals(List.of(2L, 5L), budget.getSkipped(), "skipped IDs in the order they were considered");
        assertEquals(100, budget.getPowerUsed());
        assertEquals(0, budget.getPowerRemaining());
        StagePlan capped = s.plan(100, 2, 0);
        assertEquals(List.of(1L, 3L), ids(capped.getSelected()));
        assertEquals(List.of(2L, 4L, 5L), capped.getSkipped(), "4 fits the 10 left but the 2 slots are full");
        assertEquals(90, capped.getPowerUsed());
        StagePlan both = s.plan(200, 3, 0);
        assertEquals(List.of(1L, 3L, 2L), ids(both.getSelected()));
        assertEquals(List.of(4L, 5L), both.getSkipped());
        assertEquals(60, both.getPowerRemaining());
        StagePlan tight = s.plan(55, 4, 0);
        assertEquals(List.of(3L, 4L), ids(tight.getSelected()), "1 (60) never fits 55; keep checking later acts");
        assertEquals(List.of(1L, 2L, 5L), tight.getSkipped());
        assertEquals(40, tight.getPowerUsed());
        assertEquals(15, tight.getPowerRemaining());
    }

    @Test
    void t2_planFiltersOutActsBelowMinPriority_m1() {
        PlanService s = new PlanService(new Stubs.StubRepo(
                new Stubs.FixedAct(5, 20, 1),
                new Stubs.FixedAct(2, 50, 2),
                new Stubs.FixedAct(4, 10, 1),
                new Stubs.FixedAct(1, 60, 3),
                new Stubs.FixedAct(3, 30, 5)));
        StagePlan two = s.plan(100, 5, 2);
        assertEquals(List.of(3L, 1L), ids(two.getSelected()));
        assertEquals(List.of(2L), two.getSkipped(), "acts 4 and 5 (priority 1) are filtered out: in neither list");
        assertEquals(90, two.getPowerUsed());
        StagePlan five = s.plan(100, 5, 5);
        assertEquals(List.of(3L), ids(five.getSelected()), "minPriority 5 keeps only priority-5 acts");
        assertEquals(List.of(), five.getSkipped());
        StagePlan none = new PlanService(new Stubs.StubRepo(new Stubs.FixedAct(8, 5, 4))).plan(50, 3, 5);
        assertEquals(List.of(), none.getSelected());
        assertEquals(List.of(), none.getSkipped());
        assertEquals(0, none.getPowerUsed());
        assertEquals(50, none.getPowerRemaining());
    }

    @Test
    void t2_planIsPolymorphicWithoutTypeChecks_m1() {
        // FixedAct is a third subclass: only calls through the Act reference plan all of them correctly.
        PlanService s = new PlanService(new Stubs.StubRepo(
                new Stubs.FixedAct(10, 40, 3),
                dj(11, 20, 0, 1, false),
                new Stubs.FixedAct(12, 999, 5)));
        StagePlan p = s.plan(100, 3, 0);
        assertEquals(List.of(10L, 11L), ids(p.getSelected()));
        assertEquals(List.of(12L), p.getSkipped());
        assertEquals(List.of("FixedAct", "DjSet"), p.getSelected().stream().map(PlanLine::getType).toList(), "type = getType() of each act");
        assertEquals(List.of(40, 9), p.getSelected().stream().map(PlanLine::getPowerUnits).toList(), "DjSet 11 = 2 x 2 + 5 x 1");
        assertEquals(List.of(3, 2), p.getSelected().stream().map(PlanLine::getPriority).toList());
        SourceScan.assertNoTypeChecks(SERVICE_SRC, "BandAct", "DjSet", "FixedAct");
    }

    static List<Long> ids(List<PlanLine> lines) {
        return lines.stream().map(PlanLine::getId).toList();
    }
}
