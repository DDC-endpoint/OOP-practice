package marking;

import edu.practice.festival.exception.ActNotFoundException;
import edu.practice.festival.exception.GlobalExceptionHandler;
import edu.practice.festival.model.Act;
import edu.practice.festival.model.NewDjSet;
import edu.practice.festival.repository.ActRepository;
import edu.practice.festival.service.PlanService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * M2 Task 3 – Validation, lookup and error handling [20 marks].
 * Service tests use a stub repository holding only the acts each test passes in.
 * The error-mapping tests use a tiny throw-only controller plus YOUR GlobalExceptionHandler,
 * so they don't depend on the Task 4 endpoints.
 */
class Task3Test {

    @RestController
    static class Thrower {
        @GetMapping("/boom/missing")
        public String missing() { throw new ActNotFoundException(42); }

        @GetMapping("/boom/bad")
        public String bad() { throw new IllegalArgumentException("budget must be positive"); }
    }

    static MockMvc mvc() {
        return MockMvcBuilders.standaloneSetup(new Thrower()).setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    static NewDjSet body(long id, int durationMin, int crew, int decks, boolean encore) {
        return new NewDjSet(id, durationMin, crew, decks, encore);
    }

    // ---- 3.1 [6 marks]: power(id) returns the act's own powerUnits(); unknown ID -> ActNotFoundException ----

    @Test
    void t3_powerReturnsTheActsOwnPowerUnits_m3() {
        // FixedAct has a chosen power, so this checks the service, not your Task 1 maths.
        PlanService service = new PlanService(new Stubs.StubRepo(new Stubs.FixedAct(9, 375, 4), new Stubs.FixedAct(4, 305, 1)));
        assertEquals(375, service.power(9));
        assertEquals(305, service.power(4));
    }

    @Test
    void t3_unknownIdThrowsActNotFound_m3() {
        PlanService service = new PlanService(new ActRepository());
        assertThrows(ActNotFoundException.class, () -> service.power(999));
        assertThrows(ActNotFoundException.class, () -> service.power(0));
        PlanService stubbed = new PlanService(new Stubs.StubRepo(new Stubs.FixedAct(9, 375, 4)));
        assertThrows(ActNotFoundException.class, () -> stubbed.power(10));
    }

    // ---- 3.2 [7 marks]: addDj validates every field, rejects a duplicate ID, then saves a DjSet ----

    @Test
    void t3_addDjSavesAValidSet_m3() {
        Stubs.StubRepo repo = new Stubs.StubRepo(new Stubs.FixedAct(1, 28, 1));
        PlanService service = new PlanService(repo);
        Act created = service.addDj(body(4, 30, 1, 1, false));
        assertEquals("DjSet", created.getType(), "addDj creates a DjSet");
        assertEquals(4L, created.getId());
        assertEquals(30, created.getDurationMin());
        assertEquals(1, created.getCrew());
        assertEquals(1, Reflect.call(created, "getDecks"));
        assertEquals(false, Reflect.call(created, "isEncore"));
        assertEquals(12, created.powerUnits(), "paper: DjSet 4 draws 12");
        assertNotNull(repo.find(4), "the new set must be saved in the repository");
        assertEquals("DjSet", repo.find(4).getType());
        // range limits are inclusive
        Act max = service.addDj(body(10_000, 240, 50, 8, true));
        assertEquals(138, max.powerUnits());
        assertEquals(true, Reflect.call(max, "isEncore"));
        assertNotNull(repo.find(10_000));
        assertEquals(7, service.addDj(body(5, 10, 0, 1, false)).powerUnits());
        assertNotNull(repo.find(5));
    }

    @Test
    void t3_addDjRejectsOutOfRangeFields_m2() {
        Stubs.StubRepo repo = new Stubs.StubRepo(new Stubs.FixedAct(1, 28, 1));
        PlanService service = new PlanService(repo);
        NewDjSet[] bad = {
                body(0, 30, 1, 1, false), body(10_001, 30, 1, 1, false),
                body(6, 9, 1, 1, false), body(6, 241, 1, 1, false),
                body(6, 30, -1, 1, false), body(6, 30, 51, 1, false),
                body(6, 30, 1, 0, false), body(6, 30, 1, 9, true)};
        for (NewDjSet b : bad) {
            assertThrows(IllegalArgumentException.class, () -> service.addDj(b),
                    "id " + b.getId() + ", durationMin " + b.getDurationMin() + ", crew " + b.getCrew() + ", decks " + b.getDecks());
        }
        assertEquals(1, repo.all().size(), "rejected sets must not be stored");
        assertNull(repo.find(6));
        assertEquals(6L, service.addDj(body(6, 30, 1, 1, false)).getId(), "a valid set is still accepted afterwards");
    }

    @Test
    void t3_addDjRejectsDuplicateId_m2() {
        Stubs.StubRepo repo = new Stubs.StubRepo(new Stubs.FixedAct(7, 50, 1));
        PlanService service = new PlanService(repo);
        assertThrows(IllegalArgumentException.class, () -> service.addDj(body(7, 30, 1, 1, false)));
        assertEquals("FixedAct", repo.find(7).getType(), "a duplicate must not replace act 7");
        service.addDj(body(8, 60, 2, 3, true));
        assertThrows(IllegalArgumentException.class, () -> service.addDj(body(8, 20, 0, 1, false)),
                "sets added through addDj count too");
        assertEquals(60, repo.find(8).getDurationMin(), "the first set 8 must be kept");
    }

    // ---- 3.3 [7 marks]: plan rejects bad parameters; handler maps 400 / 404 to ErrorResponse ----

    @Test
    void t3_planRejectsBadBudgetSlotsAndMinPriority_m3() {
        PlanService service = new PlanService(new Stubs.StubRepo(new Stubs.FixedAct(1, 10, 1)));
        assertThrows(IllegalArgumentException.class, () -> service.plan(0, 3, 0), "budget 0");
        assertThrows(IllegalArgumentException.class, () -> service.plan(-5, 3, 0), "budget -5");
        assertThrows(IllegalArgumentException.class, () -> service.plan(60, 0, 0), "maxSlots 0");
        assertThrows(IllegalArgumentException.class, () -> service.plan(60, -2, 0), "maxSlots -2");
        assertThrows(IllegalArgumentException.class, () -> service.plan(60, 3, -1), "minPriority -1");
        assertThrows(IllegalArgumentException.class, () -> service.plan(60, 3, 6), "minPriority 6");
        assertDoesNotThrow(() -> service.plan(1, 1, 0), "budget 1, maxSlots 1, minPriority 0 are valid");
        assertDoesNotThrow(() -> service.plan(60, 3, 5), "minPriority 5 is valid");
    }

    @Test
    void t3_illegalArgumentGives400BadRequest_m2() throws Exception {
        mvc().perform(get("/boom/bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void t3_actNotFoundGives404NotFound_m2() throws Exception {
        mvc().perform(get("/boom/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }
}
