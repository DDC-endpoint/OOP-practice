package marking;

import edu.practice.ferry.FerryApplication;
import edu.practice.ferry.exception.VehicleNotFoundException;
import edu.practice.ferry.model.LoadLine;
import edu.practice.ferry.model.LoadPlan;
import edu.practice.ferry.model.NewLorry;
import edu.practice.ferry.service.LoadService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * M3 Task 4 – REST endpoints [20 marks].
 * LoadService is replaced by a Mockito mock (@MockitoBean, Spring Boot 4), so these marks are about YOUR controller only
 * (mapping, @PathVariable, @RequestParam default, @RequestBody, 201, 204) and not your Task 1-3 logic.
 */
@SpringBootTest(classes = FerryApplication.class)
@AutoConfigureMockMvc
class Task4Test {

    static final String NEW_LORRY_JSON =
            "{\"id\":4,\"lengthCm\":1200,\"weightKg\":9500,\"axles\":2,\"hazardousLoad\":false}";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    LoadService service;

    /** NewLorry is a plain class (no equals), so match the JSON body field by field. */
    static NewLorry bodyIs(long id, int lengthCm, int weightKg, int axles, boolean hazardousLoad) {
        return argThat(b -> b != null && b.getId() == id && b.getLengthCm() == lengthCm && b.getWeightKg() == weightKg
                && b.getAxles() == axles && b.isHazardousLoad() == hazardousLoad);
    }

    static LoadPlan plan(int deckCm, int maxWeightKg) {
        return new LoadPlan(deckCm, 1940, deckCm - 1940, maxWeightKg, 10820, maxWeightKg - 10820,
                List.of(new LoadLine(4, "Lorry", 3, 1400, 9500), new LoadLine(1, "Car", 2, 540, 1320)), List.of(2L, 6L));
    }

    // ---- 4.1 (4 marks): GET /vehicles/{id}/deck -> {"deckCm":n} ----

    @Test
    void t4_getDeckReturnsDeckCmJson_m2() throws Exception {
        when(service.deck(1)).thenReturn(540);
        mvc.perform(get("/vehicles/1/deck"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deckCm").value(540));
    }

    @Test
    void t4_getDeckUsesThePathVariable_m2() throws Exception {
        when(service.deck(42)).thenReturn(777);
        mvc.perform(get("/vehicles/42/deck"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deckCm").value(777));
        verify(service).deck(42L);
    }

    // ---- 4.2 (5 marks): POST /vehicles/lorry with a NewLorry body -> 201 + created vehicle ----

    @Test
    void t4_postLorryReturns201Created_m2() throws Exception {
        when(service.addLorry(any())).thenReturn(new Stubs.FixedVehicle(4, 9500, 1400, 3));
        mvc.perform(post("/vehicles/lorry").contentType(MediaType.APPLICATION_JSON).content(NEW_LORRY_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void t4_postLorryPassesBodyAndReturnsCreatedVehicle_m3() throws Exception {
        when(service.addLorry(any())).thenReturn(new Stubs.FixedVehicle(4, 9500, 1400, 3));
        mvc.perform(post("/vehicles/lorry").contentType(MediaType.APPLICATION_JSON).content(NEW_LORRY_JSON))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.weightKg").value(9500));
        verify(service).addLorry(bodyIs(4, 1200, 9500, 2, false));
        mvc.perform(post("/vehicles/lorry").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":7,\"lengthCm\":800,\"weightKg\":3000,\"axles\":5,\"hazardousLoad\":true}"))
                .andExpect(status().is2xxSuccessful());
        verify(service).addLorry(bodyIs(7, 800, 3000, 5, true));
    }

    // ---- 4.3 (7 marks): GET /vehicles/load?deckCm=&maxWeightKg=&excludeHazardous= (defaults to false) ----

    @Test
    void t4_loadPassesAllParamsAndReturnsLoadPlan_m4() throws Exception {
        when(service.load(2500, 12000, true)).thenReturn(plan(2500, 12000));
        mvc.perform(get("/vehicles/load").param("deckCm", "2500").param("maxWeightKg", "12000").param("excludeHazardous", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deckCm").value(2500))
                .andExpect(jsonPath("$.deckUsed").value(1940))
                .andExpect(jsonPath("$.deckRemaining").value(560))
                .andExpect(jsonPath("$.maxWeightKg").value(12000))
                .andExpect(jsonPath("$.weightUsed").value(10820))
                .andExpect(jsonPath("$.weightRemaining").value(1180))
                .andExpect(jsonPath("$.selected[0].id").value(4))
                .andExpect(jsonPath("$.selected[0].type").value("Lorry"))
                .andExpect(jsonPath("$.selected[1].deckCm").value(540))
                .andExpect(jsonPath("$.skipped[0]").value(2))
                .andExpect(jsonPath("$.skipped[1]").value(6));
        verify(service).load(2500, 12000, true);
    }

    @Test
    void t4_loadExcludeHazardousDefaultsToFalse_m3() throws Exception {
        when(service.load(3000, 20000, false)).thenReturn(plan(3000, 20000));
        mvc.perform(get("/vehicles/load").param("deckCm", "3000").param("maxWeightKg", "20000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deckCm").value(3000));
        verify(service).load(3000, 20000, false);
        when(service.load(900, 4000, false)).thenReturn(plan(900, 4000));
        mvc.perform(get("/vehicles/load?deckCm=900&maxWeightKg=4000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maxWeightKg").value(4000));
        verify(service).load(900, 4000, false);
    }

    // ---- 4.4 (4 marks): DELETE /vehicles/{id} -> 204, or 404 if the ID is unknown ----

    @Test
    void t4_deleteReturns204NoContent_m2() throws Exception {
        mvc.perform(delete("/vehicles/3")).andExpect(status().isNoContent());
        verify(service).remove(3L);
        mvc.perform(delete("/vehicles/55")).andExpect(status().isNoContent());
        verify(service).remove(55L);
    }

    @Test
    void t4_deleteUnknownIdGives404_m2() throws Exception {
        doThrow(new VehicleNotFoundException(99)).when(service).remove(99);
        mvc.perform(delete("/vehicles/99")).andExpect(status().isNotFound());
        verify(service).remove(99L);   // a missing DELETE mapping is also a 404, so check the handler really called remove
        doThrow(new VehicleNotFoundException(7)).when(service).remove(7);
        mvc.perform(delete("/vehicles/7")).andExpect(status().isNotFound());
        verify(service).remove(7L);
    }
}
