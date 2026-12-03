package marking;

import edu.practice.ferry.model.Car;
import edu.practice.ferry.model.LoadLine;
import edu.practice.ferry.model.LoadPlan;
import edu.practice.ferry.model.Vehicle;
import edu.practice.ferry.repository.VehicleRepository;
import edu.practice.ferry.service.LoadService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M3 Task 2 – Create Lorry and plan the deck load [22 marks].
 * Paper: Lorry 3 (1,650 cm, 18,000 kg, 3 axles, hazardous) -> 1,650 + 120 + 120 = 1,890 cm, priority 5.
 *        load(3000, 20000, false) -> selected [3,1], skipped [2] (Car 2 skipped on weight), deck 2,430 used, weight 19,320 used.
 * Lorry is a class YOU create, so it is reached through Reflect.
 */
class Task2Test {

    static final String LORRY = "edu.practice.ferry.model.Lorry";
    static final String SERVICE_SRC = "src/main/java/edu/practice/ferry/service/LoadService.java";

    static Vehicle lorry(long id, int lengthCm, int weightKg, int axles, boolean hazardousLoad) {
        Object o = Reflect.construct(LORRY, id, lengthCm, weightKg, axles, hazardousLoad);
        assertTrue(o instanceof Vehicle, "Lorry must extend Vehicle");
        return (Vehicle) o;
    }

    static List<Long> ids(LoadPlan p) {
        return p.getSelected().stream().map(LoadLine::getId).toList();
    }

    // ---- 2.1 (7 marks): Lorry extends Vehicle; (long, int, int, int axles, boolean hazardousLoad); fields; getters ----

    @Test
    void t2_lorryExtendsVehicle_m2() {
        Class<?> c = Reflect.require(LORRY);
        assertTrue(Reflect.extendsClass(c, Vehicle.class), "Lorry must extend Vehicle");
        assertFalse(Modifier.isAbstract(c.getModifiers()), "Lorry must be a concrete class");
    }

    @Test
    void t2_lorryConstructorChainsToVehicle_m2() {
        Vehicle l = lorry(3, 1650, 18000, 3, true);
        assertEquals(3L, l.getId());
        assertEquals(1650, l.getLengthCm());
        assertEquals(18000, l.getWeightKg());
        assertEquals("Lorry", l.getType());
        Vehicle other = lorry(61, 800, 2000, 6, false);
        assertEquals(61L, other.getId());
        assertEquals(800, other.getLengthCm());
        assertEquals(2000, other.getWeightKg());
    }

    @Test
    void t2_lorryPrivateFinalFieldsAndGetters_m3() {
        Class<?> c = Reflect.require(LORRY);
        for (String[] f : new String[][]{{"axles", "int"}, {"hazardousLoad", "boolean"}}) {
            Field field;
            try {
                field = c.getDeclaredField(f[0]);
            } catch (NoSuchFieldException e) {
                fail("Declare a field 'private final " + f[1] + " " + f[0] + "' in Lorry");
                return;
            }
            assertEquals(f[1], field.getType().getName(), f[0] + " type");
            assertTrue(Modifier.isPrivate(field.getModifiers()), f[0] + " must be private");
            assertTrue(Modifier.isFinal(field.getModifiers()), f[0] + " must be final");
        }
        Vehicle l = lorry(3, 1650, 18000, 3, true);
        assertEquals(3, Reflect.call(l, "getAxles"));
        assertEquals(true, Reflect.call(l, "isHazardousLoad"));
        Vehicle other = lorry(4, 1200, 9500, 2, false);
        assertEquals(2, Reflect.call(other, "getAxles"));
        assertEquals(false, Reflect.call(other, "isHazardousLoad"));
    }

    // ---- 2.2 (7 marks): deckCm(), priority() and the hazardous() override ----

    @Test
    void t2_lorryDeckCm_m3() {
        assertEquals(1890, lorry(3, 1650, 18000, 3, true).deckCm(), "paper: 1,650 + 120 + 40 x 3");
        assertEquals(1400, lorry(4, 1200, 9500, 2, false).deckCm(), "paper: 1,200 + 120 + 40 x 2");
        assertEquals(660, lorry(77, 300, 1000, 6, false).deckCm(), "300 + 120 + 40 x 6");
        assertEquals(2700, lorry(78, 2500, 44000, 2, true).deckCm(), "2,500 + 120 + 40 x 2");
        assertEquals(Integer.MAX_VALUE, lorry(79, Integer.MAX_VALUE - 200, 1000, 2, false).deckCm(), "exactly Integer.MAX_VALUE fits");
        RuntimeException e = assertThrows(RuntimeException.class, () -> lorry(80, Integer.MAX_VALUE - 199, 1000, 2, false).deckCm(),
                "a deck length above Integer.MAX_VALUE must throw (Math.toIntExact), not wrap round");
        assertTrue(e instanceof ArithmeticException || e instanceof IllegalArgumentException,
                "expected ArithmeticException (Math.toIntExact), got " + e.getClass().getSimpleName());
    }

    @Test
    void t2_lorryPriorityIs5WhenHazardousElse3_m2() {
        assertEquals(5, lorry(3, 1650, 18000, 3, true).priority());
        assertEquals(3, lorry(4, 1200, 9500, 2, false).priority());
        assertEquals(5, lorry(90, 300, 1000, 6, true).priority());
        assertEquals(3, lorry(91, 2500, 44000, 4, false).priority());
    }

    @Test
    void t2_lorryOverridesHazardous_m2() {
        Class<?> c = Reflect.require(LORRY);
        try {
            c.getDeclaredMethod("hazardous");
        } catch (NoSuchMethodException e) {
            fail("Lorry must override the concrete method hazardous() it inherits from Vehicle");
        }
        Vehicle yes = lorry(3, 1650, 18000, 3, true);
        Vehicle no = lorry(4, 1200, 9500, 2, false);
        assertTrue(yes.hazardous(), "a lorry with hazardousLoad=true is hazardous");
        assertFalse(no.hazardous(), "a lorry with hazardousLoad=false is not hazardous");
        assertFalse(new Car(1, 450, 1320, 5, false).hazardous(), "a Car keeps Vehicle's default (false)");
    }

    // ---- 2.3 (8 marks): LoadService.load(deckCm, maxWeightKg, excludeHazardous) ----

    @Test
    void t2_loadPaperExample_m2() {
        LoadPlan p = new LoadService(new VehicleRepository()).load(3000, 20000, false);
        assertEquals(List.of(3L, 1L), ids(p),
                "paper: selected [3,1]. Seed Lorry 3 in VehicleRepository after Task 2");
        assertEquals(List.of(2L), p.getSkipped(), "Car 2 (2,150 kg) doesn't fit the 2,000 kg left, though deck space remains");
        assertEquals(3000, p.getDeckCm());
        assertEquals(2430, p.getDeckUsed());
        assertEquals(570, p.getDeckRemaining());
        assertEquals(20000, p.getMaxWeightKg());
        assertEquals(19320, p.getWeightUsed());
        assertEquals(680, p.getWeightRemaining());
        LoadLine first = p.getSelected().get(0);
        assertEquals("Lorry", first.getType());
        assertEquals(5, first.getPriority());
        assertEquals(1890, first.getDeckCm());
        assertEquals(18000, first.getWeightKg());
    }

    @Test
    void t2_loadSortsPriorityDescDeckAscIdAsc_m2() {
        // Inserted out of order. Same priority -> smaller deckCm first; same priority and deckCm -> lower ID first.
        LoadService s = new LoadService(new Stubs.StubRepo(
                new Stubs.FixedVehicle(30, 100, 500, 1),
                new Stubs.FixedVehicle(7, 100, 500, 1),
                new Stubs.FixedVehicle(12, 100, 200, 1),
                new Stubs.FixedVehicle(50, 100, 900, 4),
                new Stubs.FixedVehicle(2, 100, 300, 2),
                new Stubs.FixedVehicle(41, 100, 50, 2)));
        LoadPlan p = s.load(100_000, 100_000, false);
        assertEquals(List.of(50L, 41L, 2L, 12L, 7L, 30L), ids(p), "priority DESC, then deckCm ASC, then ID ASC");
        assertEquals(List.of(900, 50, 300, 200, 500, 500), p.getSelected().stream().map(LoadLine::getDeckCm).toList());
        assertEquals(List.of(4, 2, 2, 1, 1, 1), p.getSelected().stream().map(LoadLine::getPriority).toList());
        assertEquals(List.of(), p.getSkipped());
        assertEquals(2450, p.getDeckUsed());
        assertEquals(600, p.getWeightUsed());
    }

    @Test
    void t2_loadNeedsBothDeckAndWeightAndKeepsGoing_m2() {
        LoadService s = new LoadService(new Stubs.StubRepo(
                new Stubs.FixedVehicle(5, 500, 100, 1),
                new Stubs.FixedVehicle(3, 6000, 100, 2),
                new Stubs.FixedVehicle(1, 5000, 400, 3),
                new Stubs.FixedVehicle(4, 1000, 600, 2),
                new Stubs.FixedVehicle(2, 3000, 900, 3)));
        // order 1, 2, 3, 4, 5
        LoadPlan a = s.load(1500, 10000, false);
        assertEquals(List.of(1L, 2L, 5L), ids(a), "3 fails on weight and 4 on deck, but 5 still fits");
        assertEquals(List.of(3L, 4L), a.getSkipped(), "skipped IDs in the order they were considered");
        assertEquals(1400, a.getDeckUsed());
        assertEquals(100, a.getDeckRemaining());
        assertEquals(8500, a.getWeightUsed());
        assertEquals(1500, a.getWeightRemaining());

        LoadPlan b = s.load(1100, 11000, false);
        assertEquals(List.of(1L, 3L), ids(b), "an exact weight fit is allowed");
        assertEquals(List.of(2L, 4L, 5L), b.getSkipped(), "4 has deck space but no weight left");
        assertEquals(0, b.getWeightRemaining());
        assertEquals(600, b.getDeckRemaining());

        LoadPlan c = s.load(1400, 50000, false);
        assertEquals(List.of(1L, 2L, 3L), ids(c), "an exact deck fit is allowed");
        assertEquals(List.of(4L, 5L), c.getSkipped());
        assertEquals(0, c.getDeckRemaining());
        assertEquals(1400, c.getDeckUsed());
    }

    @Test
    void t2_loadFiltersHazardousPolymorphicallyWithoutTypeChecks_m2() {
        // FixedVehicle is a third subclass: only calls through the Vehicle reference handle all three correctly.
        LoadService s = new LoadService(new Stubs.StubRepo(
                new Stubs.FixedVehicle(10, 1000, 200, 1, true),
                lorry(11, 300, 1000, 2, false),
                lorry(12, 400, 2000, 2, true),
                new Car(13, 400, 1000, 4, false),
                new Stubs.FixedVehicle(14, 500, 100, 9, false)));
        LoadPlan all = s.load(5000, 50000, false);
        assertEquals(List.of(14L, 12L, 11L, 13L, 10L), ids(all), "without the filter every vehicle is considered");
        assertEquals(1880, all.getDeckUsed(), "100 + 600 + 500 + 480 + 200");
        assertEquals(5500, all.getWeightUsed());

        LoadPlan safe = s.load(5000, 50000, true);
        assertEquals(List.of(14L, 11L, 13L), ids(safe), "hazardous() vehicles (a Lorry AND a non-lorry) are dropped");
        assertEquals(List.of(), safe.getSkipped(), "filtered vehicles appear in neither list");
        assertEquals(1080, safe.getDeckUsed());
        assertEquals(List.of("Lorry", "Car"), safe.getSelected().subList(1, 3).stream().map(LoadLine::getType).toList());

        LoadPlan tight = s.load(700, 50000, true);
        assertEquals(List.of(14L, 11L), ids(tight));
        assertEquals(List.of(13L), tight.getSkipped(), "10 and 12 are filtered out, so they are not skipped either");
        SourceScan.assertNoTypeChecks(SERVICE_SRC, "Car", "Lorry");
    }
}
