package marking;

import edu.practice.festival.model.BandAct;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M2 Task 1 – Complete BandAct [18 marks].
 * Paper: BandAct 1 (50 min, crew 4, 2 amp blocks) -> 3 x 4 + 6 x 2 + 4 = 28, priority 1;
 *        BandAct 2 (90 min, crew 6, 4 amp blocks, headliner) -> 3 x 6 + 6 x 4 + 6 = 48, priority 4.
 */
class Task1Test {

    static BandAct band(int durationMin, int crew, int ampBlocks, boolean headliner) {
        return new BandAct(9, durationMin, crew, ampBlocks, headliner);
    }

    static int power(int durationMin, int crew, int ampBlocks) {
        return band(durationMin, crew, ampBlocks, false).powerUnits();
    }

    /** Math.toIntExact throws ArithmeticException; an IllegalArgumentException is accepted too. */
    static void assertOverflowRejected(Executable call, String what) {
        Throwable t = assertThrows(Throwable.class, call, what + " must not return a wrapped-around int");
        assertTrue(t instanceof ArithmeticException || t instanceof IllegalArgumentException,
                what + " must throw ArithmeticException (Math.toIntExact), got " + t);
    }

    // ---- 1.1 [12 marks]: powerUnits() = 3 x ceil(durationMin / 15) + 6 x ampBlocks + crew ----

    @Test
    void t1_powerPaperExamples_m3() {
        assertEquals(28, new BandAct(1, 50, 4, 2, false).powerUnits(), "paper: 50 min = 4 started blocks -> 3 x 4 + 6 x 2 + 4");
        assertEquals(48, new BandAct(2, 90, 6, 4, true).powerUnits(), "paper: 90 min = exactly 6 blocks -> 3 x 6 + 6 x 4 + 6");
    }

    @Test
    void t1_powerRoundsUpEveryStartedFifteenMinuteBlock_m3() {
        assertEquals(3, power(1, 0, 0), "1 min is one started block");
        assertEquals(3, power(15, 0, 0), "exactly 15 min is one block");
        assertEquals(6, power(16, 0, 0), "16 min starts a second block");
        assertEquals(6, power(30, 0, 0));
        assertEquals(9, power(31, 0, 0));
        assertEquals(48, power(239, 0, 0), "239 min = 16 started blocks");
        assertEquals(48, power(240, 0, 0), "240 min = exactly 16 blocks");
    }

    @Test
    void t1_powerAddsAmpBlocksAndCrew_m3() {
        assertEquals(22, power(60, 10, 0), "3 x 4 + 0 + 10");
        assertEquals(39, power(45, 0, 5), "3 x 3 + 6 x 5 + 0");
        assertEquals(46, power(100, 7, 3), "100 min = 7 started blocks -> 21 + 18 + 7");
        assertEquals(46, band(100, 7, 3, true).powerUnits(), "headliner does not change the power");
    }

    @Test
    void t1_powerIsSafeNearIntMax_m3() {
        // (durationMin + 14) / 15 in int arithmetic overflows here; the right answer is 143,165,577 blocks.
        assertEquals(429_496_731, power(Integer.MAX_VALUE, 0, 0), "3 x 143,165,577 started blocks");
        // 3 x 1 + 6 x 357,913,940 + 4 lands exactly on Integer.MAX_VALUE.
        assertEquals(Integer.MAX_VALUE, power(15, 4, 357_913_940), "exactly Integer.MAX_VALUE still fits");
        assertOverflowRejected(() -> power(15, 5, 357_913_940), "one unit over Integer.MAX_VALUE");
        assertOverflowRejected(() -> power(240, 50, Integer.MAX_VALUE), "6 x Integer.MAX_VALUE amp blocks");
    }

    // ---- 1.2 [6 marks]: priority() = 4 headliner, else 3 if durationMin >= 60, else 1 ----

    @Test
    void t1_headlinerHasPriorityFour_m2() {
        assertEquals(4, new BandAct(2, 90, 6, 4, true).priority(), "paper: BandAct 2 is a headliner");
        assertEquals(4, band(20, 1, 0, true).priority(), "a short headliner set is still 4");
    }

    @Test
    void t1_longSetHasPriorityThree_m2() {
        assertEquals(3, band(60, 2, 1, false).priority(), "exactly 60 min counts as long");
        assertEquals(3, band(90, 6, 4, false).priority());
        assertEquals(3, band(200, 0, 0, false).priority());
    }

    @Test
    void t1_otherSetsHavePriorityOne_m2() {
        assertEquals(1, new BandAct(1, 50, 4, 2, false).priority(), "paper: BandAct 1");
        assertEquals(1, band(59, 3, 3, false).priority(), "59 min is not long");
        assertEquals(1, band(10, 0, 0, false).priority());
    }
}
