package marking;

import edu.practice.toolhire.dto.NewHandToolHire;
import edu.practice.toolhire.dto.Quote;
import edu.practice.toolhire.error.ApiExceptionHandler;
import edu.practice.toolhire.error.DuplicateHireException;
import edu.practice.toolhire.error.HireNotFoundException;
import edu.practice.toolhire.model.HandToolHire;
import edu.practice.toolhire.model.Hire;
import edu.practice.toolhire.repo.HireRepository;
import edu.practice.toolhire.service.HireService;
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
 * M2 Task 3 – Service lookup, validation, return and HTTP errors [20 marks].
 * The error-mapping tests use a tiny throw-only controller plus YOUR ApiExceptionHandler,
 * so they don't depend on the Task 4 endpoints.
 */
class Task3Test {

    @RestController
    static class Thrower {
        @GetMapping("/boom/missing")
        public String missing() { throw new HireNotFoundException(42); }

        @GetMapping("/boom/bad")
        public String bad() { throw new IllegalArgumentException("minRisk must be from 1 to 3"); }

        @GetMapping("/boom/duplicate")
        public String duplicate() { throw new DuplicateHireException("Reference already exists: TS-101"); }
    }

    static MockMvc mvc() {
        return MockMvcBuilders.standaloneSetup(new Thrower()).setControllerAdvice(new ApiExceptionHandler()).build();
    }

    // ---- 4 marks: quote(id) builds a Quote from the hire's own rules; unknown ID -> HireNotFoundException ----

    @Test
    void t3_quoteUsesTheHiresOwnCostAndRisk_m2() {
        HireService service = new HireService(new Stubs.StubRepo(
                new Stubs.FixedHire(9, "ZED-9", 12, 375, 3), new Stubs.FixedHire(4, "QUA-4", 2, 305, 1)));
        Quote q = service.quote(9);
        assertEquals(9L, q.id());
        assertEquals("ZED-9", q.reference());
        assertEquals(12, q.days());
        assertEquals(3, q.riskLevel());
        assertEquals(375, q.costPence());
        Quote other = service.quote(4);
        assertEquals(305, other.costPence());
        assertEquals(1, other.riskLevel());
        assertEquals("QUA-4", other.reference());
    }

    @Test
    void t3_unknownIdThrowsHireNotFound_m2() {
        HireService service = new HireService(new HireRepository());
        assertThrows(HireNotFoundException.class, () -> service.quote(999));
        assertThrows(HireNotFoundException.class, () -> service.quote(0));
        assertThrows(HireNotFoundException.class, () -> service.quote(-7));
    }

    // ---- 6 marks: addHandTool validates, trims and upper-cases, then saves a HandToolHire ----

    @Test
    void t3_addHandToolSavesTrimmedUpperCaseReference_m2() {
        HireRepository repo = new HireRepository();
        Hire created = new HireService(repo).addHandTool(new NewHandToolHire(5, "  ts-105 ", 14, 300));
        assertTrue(created instanceof HandToolHire, "addHandTool creates a HandToolHire");
        assertEquals(5L, created.getId());
        assertEquals("TS-105", created.getReference(), "the reference must be trimmed and stored in upper case");
        assertEquals(14, created.getDays());
        assertEquals(300, Reflect.call(created, "getDailyRatePence"));
        assertNotNull(repo.find(5), "the new hire must be saved in the repository");
        assertEquals("TS-105", repo.find(5).getReference());
        // range limits are inclusive
        HireService service = new HireService(repo);
        assertEquals(6L, service.addHandTool(new NewHandToolHire(6, "Max-6", 60, 50_000)).getId());
        assertEquals("MAX-6", repo.find(6).getReference());
        assertEquals(7L, service.addHandTool(new NewHandToolHire(7, "MIN-7", 1, 1)).getId());
        assertNotNull(repo.find(7));
    }

    @Test
    void t3_addHandToolRejectsBadIdAndBlankReference_m2() {
        HireRepository repo = new HireRepository();
        HireService service = new HireService(repo);
        int before = repo.all().size();
        assertThrows(IllegalArgumentException.class, () -> service.addHandTool(new NewHandToolHire(0, "TS-200", 3, 100)));
        assertThrows(IllegalArgumentException.class, () -> service.addHandTool(new NewHandToolHire(-4, "TS-200", 3, 100)));
        assertThrows(IllegalArgumentException.class, () -> service.addHandTool(new NewHandToolHire(8, null, 3, 100)));
        assertThrows(IllegalArgumentException.class, () -> service.addHandTool(new NewHandToolHire(8, "", 3, 100)));
        assertThrows(IllegalArgumentException.class, () -> service.addHandTool(new NewHandToolHire(8, "   ", 3, 100)));
        assertEquals(before, repo.all().size(), "rejected hires must not be stored");
        assertNull(repo.find(8));
    }

    @Test
    void t3_addHandToolRejectsOutOfRangeDaysAndRate_m2() {
        HireRepository repo = new HireRepository();
        HireService service = new HireService(repo);
        assertThrows(IllegalArgumentException.class, () -> service.addHandTool(new NewHandToolHire(8, "W-8", 0, 100)));
        assertThrows(IllegalArgumentException.class, () -> service.addHandTool(new NewHandToolHire(8, "W-8", -5, 100)));
        assertThrows(IllegalArgumentException.class, () -> service.addHandTool(new NewHandToolHire(8, "W-8", 61, 100)));
        assertThrows(IllegalArgumentException.class, () -> service.addHandTool(new NewHandToolHire(8, "W-8", 3, 0)));
        assertThrows(IllegalArgumentException.class, () -> service.addHandTool(new NewHandToolHire(8, "W-8", 3, 50_001)));
        assertNull(repo.find(8), "rejected hires must not be stored");
    }

    // ---- 4 marks: duplicate ID or reference (ignoring case and spaces) -> DuplicateHireException ----

    @Test
    void t3_duplicateIdThrowsDuplicateHire_m2() {
        HireRepository repo = new HireRepository();
        HireService service = new HireService(repo);
        assertThrows(DuplicateHireException.class, () -> service.addHandTool(new NewHandToolHire(1, "TS-777", 3, 100)));
        assertThrows(DuplicateHireException.class, () -> service.addHandTool(new NewHandToolHire(2, "TS-888", 5, 120)));
        assertEquals("TS-101", repo.find(1).getReference(), "a duplicate must not replace hire 1");
        assertEquals("TS-102", repo.find(2).getReference(), "a duplicate must not replace hire 2");
    }

    @Test
    void t3_duplicateReferenceIgnoringCaseThrowsDuplicateHire_m2() {
        HireRepository repo = new HireRepository();
        HireService service = new HireService(repo);
        assertThrows(DuplicateHireException.class, () -> service.addHandTool(new NewHandToolHire(8, " ts-102 ", 3, 100)));
        assertThrows(DuplicateHireException.class, () -> service.addHandTool(new NewHandToolHire(9, "Ts-101", 3, 100)));
        assertNull(repo.find(8), "a duplicate reference must not be stored");
        assertNull(repo.find(9));
        service.addHandTool(new NewHandToolHire(10, "TS-110", 3, 100));
        assertThrows(DuplicateHireException.class, () -> service.addHandTool(new NewHandToolHire(11, "ts-110", 3, 100)),
                "references added through addHandTool count too");
    }

    // ---- 6 marks: returnHire removes; report rejects bad minRisk; handler maps 400 / 404 / 409 to ApiError ----

    @Test
    void t3_returnHireRemovesAndReturnsFinalQuote_m2() {
        Stubs.StubRepo repo = new Stubs.StubRepo(
                new Stubs.FixedHire(5, "R-5", 4, 640, 2), new Stubs.FixedHire(6, "R-6", 1, 10, 1));
        HireService service = new HireService(repo);
        Quote q = service.returnHire(5);
        assertEquals(5L, q.id());
        assertEquals(640, q.costPence());
        assertEquals("R-5", q.reference());
        assertNull(repo.find(5), "the returned hire must be removed");
        assertNotNull(repo.find(6), "other hires stay");
        assertThrows(HireNotFoundException.class, () -> service.returnHire(5), "a second return of the same hire is 404");
        assertThrows(HireNotFoundException.class, () -> service.returnHire(999));
    }

    @Test
    void t3_reportRejectsMinRiskOutsideOneToThree_m1() {
        HireService service = new HireService(new Stubs.StubRepo(new Stubs.FixedHire(1, "F-1", 1, 10, 1)));
        assertThrows(IllegalArgumentException.class, () -> service.report(0));
        assertThrows(IllegalArgumentException.class, () -> service.report(4));
        assertThrows(IllegalArgumentException.class, () -> service.report(-2));
    }

    @Test
    void t3_illegalArgumentGives400BadRequest_m1() throws Exception {
        mvc().perform(get("/boom/bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void t3_hireNotFoundGives404NotFound_m1() throws Exception {
        mvc().perform(get("/boom/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void t3_duplicateGives409Conflict_m1() throws Exception {
        mvc().perform(get("/boom/duplicate"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }
}
