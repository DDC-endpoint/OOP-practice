package marking;

import edu.practice.toolhire.model.HandToolHire;
import edu.practice.toolhire.model.Hire;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M2 Task 1 – Complete HandToolHire [18 marks].
 * Paper: 9 days at 400 p -> 7 billable days -> 2,800 p; 3 days at 650 p -> 1,950 p; 7 days bills 5.
 * getDailyRatePence() is reached through Reflect so the tests compile before you add it.
 */
class Task1Test {

    static int cost(int days, int dailyRatePence) {
        return new HandToolHire(9, "T-9", days, dailyRatePence).costPence();
    }

    /** Validation may live in the constructor (as the paper asks) or in costPence(): both are accepted. */
    static void assertRejected(int days, int dailyRatePence, String what) {
        Executable build = () -> new HandToolHire(9, "T-9", days, dailyRatePence).costPence();
        assertThrows(IllegalArgumentException.class, build, what + " must throw IllegalArgumentException");
    }

    // ---- 4 marks: inheritance, private final rate field, constructor chaining, public getter ----

    @Test
    void t1_extendsHireWithPrivateFinalRateField_m2() {
        assertEquals(Hire.class, HandToolHire.class.getSuperclass(), "HandToolHire must extend Hire");
        Field rate;
        try {
            rate = HandToolHire.class.getDeclaredField("dailyRatePence");
        } catch (NoSuchFieldException e) {
            fail("Declare a field 'private final int dailyRatePence' in HandToolHire");
            return;
        }
        assertEquals(int.class, rate.getType(), "dailyRatePence is an int");
        assertTrue(Modifier.isFinal(rate.getModifiers()), "dailyRatePence must be final");
        assertTrue(Modifier.isPrivate(rate.getModifiers()), "dailyRatePence must be private");
    }

    @Test
    void t1_constructorChainsAndGetterReturnsRate_m2() {
        HandToolHire h = new HandToolHire(1, "TS-101", 9, 400);
        assertEquals(1L, h.getId());
        assertEquals("TS-101", h.getReference());
        assertEquals(9, h.getDays());
        assertEquals(400, Reflect.call(h, "getDailyRatePence"));
        HandToolHire other = new HandToolHire(77, "ZZ-77", 33, 999);
        assertEquals(77L, other.getId());
        assertEquals("ZZ-77", other.getReference());
        assertEquals(33, other.getDays());
        assertEquals(999, Reflect.call(other, "getDailyRatePence"));
    }

    // ---- 6 marks: costPence() = dailyRatePence x billable days (each 7-day week bills at most 5) ----

    @Test
    void t1_costPaperExamples_m2() {
        assertEquals(2800, cost(9, 400), "paper: 9 days = 1 week (5) + 2 = 7 billable x 400");
        assertEquals(1950, cost(3, 650), "paper: 3 days x 650");
        assertEquals(500, cost(7, 100), "paper: a full week bills 5 days");
    }

    @Test
    void t1_costCapsEveryWeekAtFiveDays_m2() {
        assertEquals(100, cost(1, 100));
        assertEquals(500, cost(5, 100));
        assertEquals(500, cost(6, 100), "6 leftover days still bill only 5");
        assertEquals(600, cost(8, 100), "1 week + 1 day");
        assertEquals(1000, cost(13, 100), "1 week + 6 days -> 5 + 5");
        assertEquals(1000, cost(14, 100), "2 weeks");
        assertEquals(1100, cost(15, 100));
        assertEquals(555, cost(20, 37), "2 weeks + 6 days = 15 billable x 37");
    }

    @Test
    void t1_largeDayCountsDoNotOverflow_m2() {
        // days * 5 overflows an int; Integer.MAX_VALUE days = 306,783,378 weeks + 1 day = 1,533,916,891 billable.
        assertEquals(1_533_916_891, cost(Integer.MAX_VALUE, 1));
        assertEquals(1_533_916_890, cost(Integer.MAX_VALUE - 1, 1), "exactly 306,783,378 weeks");
    }

    // ---- 2 marks: riskLevel() ----

    @Test
    void t1_riskLevelIsAlwaysOne_m2() {
        assertEquals(1, new HandToolHire(1, "TS-101", 9, 400).riskLevel());
        assertEquals(1, new HandToolHire(8, "Q-8", 60, 50_000).riskLevel());
    }

    // ---- 6 marks: reject non-positive days/rate and a cost that overflows int (IllegalArgumentException) ----

    @Test
    void t1_rejectsNonPositiveDays_m2() {
        assertRejected(0, 400, "days 0");
        assertRejected(-1, 400, "days -1");
        assertRejected(Integer.MIN_VALUE, 50, "days Integer.MIN_VALUE");
    }

    @Test
    void t1_rejectsNonPositiveRate_m2() {
        assertRejected(9, 0, "dailyRatePence 0");
        assertRejected(9, -50, "dailyRatePence -50");
    }

    @Test
    void t1_overflowingCostThrowsIllegalArgument_m2() {
        assertRejected(Integer.MAX_VALUE, 2, "1,533,916,891 x 2 > Integer.MAX_VALUE");
        assertRejected(70, Integer.MAX_VALUE, "50 billable days x MAX rate");
        assertEquals(2_147_483_640, cost(14, 214_748_364), "a large cost that fits must still be returned");
    }
}
