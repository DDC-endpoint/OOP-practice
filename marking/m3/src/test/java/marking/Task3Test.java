package marking;

import edu.practice.ferry.exception.GlobalExceptionHandler;
import edu.practice.ferry.exception.VehicleNotFoundException;
import edu.practice.ferry.model.NewLorry;
import edu.practice.ferry.model.Vehicle;
import edu.practice.ferry.repository.VehicleRepository;
import edu.practice.ferry.service.LoadService;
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
 * M3 Task 3 – Lookup, removal, validation and HTTP errors [20 marks].
 * The error-mapping tests use a tiny throw-only controller plus YOUR GlobalExceptionHandler,
 * so they don't depend on the Task 4 endpoints.
 */
class Task3Test {

    static final String LORRY = "edu.practice.ferry.model.Lorry";

    @RestController
    static class Thrower {
        @GetMapping("/boom/missing")
        public String missing() { throw new VehicleNotFoundException(42); }

        @GetMapping("/boom/bad")
        public String bad() { throw new IllegalArgumentException("deckCm must be positive"); }
    }

    static MockMvc mvc() {
        return MockMvcBuilders.standaloneSetup(new Thrower()).setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    static void assertRejected(LoadService service, NewLorry body, String what) {
        assertThrows(IllegalArgumentException.class, () -> service.addLorry(body), what + " must throw IllegalArgumentException");
    }

    // ---- 3.1 (6 marks): deck(id) and remove(id); unknown ID -> VehicleNotFoundException ----

    @Test
    void t3_deckReturnsTheVehiclesOwnDeckCm_m2() {
        // FixedVehicle has a chosen deckCm, so this checks the service, not your Task 1 maths.
        LoadService service = new LoadService(new Stubs.StubRepo(
                new Stubs.FixedVehicle(9, 1500, 777, 1), new Stubs.FixedVehicle(4, 2000, 1234, 3)));
        assertEquals(777, service.deck(9));
        assertEquals(1234, service.deck(4));
    }

    @Test
    void t3_unknownIdThrowsVehicleNotFound_m2() {
        LoadService service = new LoadService(new VehicleRepository());
        assertThrows(VehicleNotFoundException.class, () -> service.deck(999));
        assertThrows(VehicleNotFoundException.class, () -> service.deck(0));
        assertThrows(VehicleNotFoundException.class, () -> service.deck(-7));
    }

    @Test
    void t3_removeDeletesOrThrowsVehicleNotFound_m2() {
        Stubs.StubRepo repo = new Stubs.StubRepo(
                new Stubs.FixedVehicle(9, 1500, 777, 1), new Stubs.FixedVehicle(4, 2000, 1234, 3));
        LoadService service = new LoadService(repo);
        service.remove(9);
        assertNull(repo.find(9), "remove(9) must delete vehicle 9");
        assertNotNull(repo.find(4), "remove(9) must not touch vehicle 4");
        assertThrows(VehicleNotFoundException.class, () -> service.remove(9), "removing the same ID twice -> not found");
        assertThrows(VehicleNotFoundException.class, () -> service.remove(123));
        assertThrows(VehicleNotFoundException.class, () -> service.deck(9), "a removed vehicle can't be looked up");
    }

    // ---- 3.2 (7 marks): addLorry validates every field and rejects a duplicate ID ----

    @Test
    void t3_addLorrySavesValidLorry_m2() {
        VehicleRepository repo = new VehicleRepository();
        LoadService service = new LoadService(repo);
        Vehicle created = service.addLorry(new NewLorry(4, 1200, 9500, 2, false));
        assertTrue(Reflect.require(LORRY).isInstance(created), "addLorry creates a Lorry");
        assertEquals(4L, created.getId());
        assertEquals(1200, created.getLengthCm());
        assertEquals(9500, created.getWeightKg());
        assertEquals(1400, created.deckCm());
        assertNotNull(repo.find(4), "the new lorry must be saved in the repository");
        // range limits are inclusive
        assertEquals(10_000L, service.addLorry(new NewLorry(10_000, 2500, 44_000, 6, true)).getId());
        Vehicle min = service.addLorry(new NewLorry(5, 300, 1000, 2, false));
        assertEquals(5L, min.getId());
        assertNotNull(repo.find(5));
        assertTrue(repo.find(10_000).hazardous(), "hazardousLoad must be passed on");
    }

    @Test
    void t3_addLorryRejectsBadIdAndLength_m2() {
        VehicleRepository repo = new VehicleRepository();
        LoadService service = new LoadService(repo);
        int before = repo.all().size();
        assertRejected(service, new NewLorry(0, 1200, 9500, 2, false), "id 0");
        assertRejected(service, new NewLorry(-1, 1200, 9500, 2, false), "id -1");
        assertRejected(service, new NewLorry(10_001, 1200, 9500, 2, false), "id 10,001");
        assertRejected(service, new NewLorry(8, 299, 9500, 2, false), "lengthCm 299");
        assertRejected(service, new NewLorry(8, 2501, 9500, 2, false), "lengthCm 2,501");
        assertEquals(before, repo.all().size(), "rejected lorries must not be stored");
        assertNull(repo.find(8));
    }

    @Test
    void t3_addLorryRejectsBadWeightAndAxles_m2() {
        VehicleRepository repo = new VehicleRepository();
        LoadService service = new LoadService(repo);
        assertRejected(service, new NewLorry(8, 1200, 999, 2, false), "weightKg 999");
        assertRejected(service, new NewLorry(8, 1200, 44_001, 2, false), "weightKg 44,001");
        assertRejected(service, new NewLorry(8, 1200, 9500, 1, false), "axles 1");
        assertRejected(service, new NewLorry(8, 1200, 9500, 7, true), "axles 7");
        assertRejected(service, new NewLorry(8, 1200, 9500, 0, false), "axles 0");
        assertNull(repo.find(8), "rejected lorries must not be stored");
    }

    @Test
    void t3_addLorryRejectsDuplicateId_m1() {
        VehicleRepository repo = new VehicleRepository();
        LoadService service = new LoadService(repo);
        assertRejected(service, new NewLorry(1, 1200, 9500, 2, false), "duplicate id 1");
        assertEquals(450, repo.find(1).getLengthCm(), "a duplicate must not replace Car 1");
        service.addLorry(new NewLorry(40, 1000, 5000, 2, false));
        assertRejected(service, new NewLorry(40, 2000, 7000, 4, true), "duplicate id 40 (added through addLorry)");
        assertEquals(1000, repo.find(40).getLengthCm(), "the first lorry 40 must be kept");
    }

    // ---- 3.3 (7 marks): load() rejects deckCm <= 0 or maxWeightKg <= 0; handler maps 400 / 404 ----

    @Test
    void t3_loadRejectsNonPositiveDeckOrWeight_m3() {
        LoadService service = new LoadService(new Stubs.StubRepo(new Stubs.FixedVehicle(1, 1000, 100, 1)));
        assertThrows(IllegalArgumentException.class, () -> service.load(0, 1000, false), "deckCm 0");
        assertThrows(IllegalArgumentException.class, () -> service.load(-250, 1000, true), "deckCm -250");
        assertThrows(IllegalArgumentException.class, () -> service.load(1000, 0, false), "maxWeightKg 0");
        assertThrows(IllegalArgumentException.class, () -> service.load(1000, -1, false), "maxWeightKg -1");
        assertEquals(1, service.load(1, 1, false).getDeckCm(), "1 cm and 1 kg are valid (positive) limits");
    }

    @Test
    void t3_illegalArgumentGives400BadRequest_m2() throws Exception {
        mvc().perform(get("/boom/bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void t3_vehicleNotFoundGives404NotFound_m2() throws Exception {
        mvc().perform(get("/boom/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }
}
