package marking;

import edu.practice.ferry.model.Car;
import edu.practice.ferry.model.Vehicle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M3 Task 1 – Complete Car [18 marks].
 * Paper: Car 1 (450 cm, 1,320 kg) -> 450 + 60 + 10 x 3 = 540 cm; Car 2 (520 cm, 2,150 kg) -> 520 + 60 + 10 x 5 = 630 cm.
 * Priority: blue badge 4; otherwise 4+ passengers 2; otherwise 1.
 */
class Task1Test {

    static int deck(int lengthCm, int weightKg) {
        return new Car(9, lengthCm, weightKg, 1, false).deckCm();
    }

    static int priority(int passengers, boolean blueBadge) {
        return new Car(9, 450, 1200, passengers, blueBadge).priority();
    }

    /** "Computed safely": an int overflow must throw (Math.toIntExact gives ArithmeticException), never wrap round. */
    static void assertOverflowThrows(int lengthCm, int weightKg, String what) {
        RuntimeException e = assertThrows(RuntimeException.class, () -> deck(lengthCm, weightKg),
                what + ": the deck length doesn't fit in an int, so deckCm() must throw (use Math.toIntExact)");
        assertTrue(e instanceof ArithmeticException || e instanceof IllegalArgumentException,
                what + ": expected ArithmeticException (Math.toIntExact), got " + e.getClass().getSimpleName());
    }

    // ---- 1.1 (12 marks): deckCm() = lengthCm + 60 + 10 x started 500 kg blocks, computed safely ----

    @Test
    void t1_deckPaperExamples_m3() {
        assertEquals(540, new Car(1, 450, 1320, 5, false).deckCm(), "paper: 1,320 kg = 3 started blocks -> 450 + 60 + 30");
        assertEquals(630, new Car(2, 520, 2150, 2, true).deckCm(), "paper: 2,150 kg = 5 started blocks -> 520 + 60 + 50");
        Vehicle asParent = new Car(1, 450, 1320, 5, false);
        assertEquals(540, asParent.deckCm(), "deckCm() must override Vehicle.deckCm()");
    }

    @Test
    void t1_deckRoundsUpEveryStartedBlock_m3() {
        assertEquals(480, deck(400, 1000), "exactly 1,000 kg is 2 blocks");
        assertEquals(490, deck(400, 1001), "1,001 kg starts a third block");
        assertEquals(470, deck(400, 1), "1 kg is one started block");
        assertEquals(370, deck(300, 499), "499 kg is one block");
        assertEquals(470, deck(380, 1500), "exactly 1,500 kg is 3 blocks");
        assertEquals(480, deck(380, 1501));
    }

    @Test
    void t1_deckIsCorrectForHugeWeights_m3() {
        // (weightKg + 499) / 500 in int arithmetic overflows near Integer.MAX_VALUE; the right answer is 4,294,968 blocks.
        assertEquals(42_949_840, deck(100, Integer.MAX_VALUE), "100 + 60 + 10 x 4,294,968");
        assertEquals(40_000_060, deck(0, 2_000_000_000), "exactly 4,000,000 blocks");
    }

    @Test
    void t1_deckOverflowThrowsInsteadOfWrapping_m3() {
        assertEquals(Integer.MAX_VALUE, deck(Integer.MAX_VALUE - 80, 1000), "exactly Integer.MAX_VALUE still fits");
        assertOverflowThrows(Integer.MAX_VALUE - 79, 1000, "one over Integer.MAX_VALUE");
        assertOverflowThrows(Integer.MAX_VALUE, Integer.MAX_VALUE, "MAX length and MAX weight");
    }

    // ---- 1.2 (6 marks): priority() ----

    @Test
    void t1_blueBadgeIsPriority4_m2() {
        assertEquals(4, new Car(2, 520, 2150, 2, true).priority(), "paper: Car 2 has a blue badge");
        assertEquals(4, priority(6, true), "a blue badge beats the passenger rule");
        assertEquals(4, priority(0, true));
    }

    @Test
    void t1_fourOrMorePassengersIsPriority2_m2() {
        assertEquals(2, new Car(1, 450, 1320, 5, false).priority(), "paper: Car 1 has 5 passengers");
        assertEquals(2, priority(4, false), "4 passengers is '4 or more'");
        assertEquals(2, priority(9, false));
    }

    @Test
    void t1_otherCarsArePriority1_m2() {
        assertEquals(1, priority(3, false), "3 passengers and no badge");
        assertEquals(1, priority(1, false));
        assertEquals(1, priority(0, false));
    }
}
