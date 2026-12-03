package marking;

import edu.practice.toolhire.ToolHireApplication;
import edu.practice.toolhire.dto.HireReport;
import edu.practice.toolhire.dto.NewHandToolHire;
import edu.practice.toolhire.dto.Quote;
import edu.practice.toolhire.service.HireService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * M2 Task 4 – REST endpoints [20 marks].
 * HireService is replaced by a Mockito mock, so these marks are about YOUR controller only
 * (mapping, @PathVariable, @RequestParam default, @RequestBody, 201, 204) and not your Task 1-3 logic.
 */
@SpringBootTest(classes = ToolHireApplication.class)
@AutoConfigureMockMvc
class Task4Test {

    static final String CONTROLLER_SRC = "src/main/java/edu/practice/toolhire/controller/HireController.java";
    static final String NEW_HIRE_JSON = "{\"id\":5,\"reference\":\"TS-105\",\"days\":14,\"dailyRatePence\":300}";

    @Autowired
    MockMvc mvc;

    @MockBean
    HireService service;

    static HireReport report(int minRisk) {
        Map<Integer, Integer> byRisk = new TreeMap<>(Map.of(2, 1, 3, 1));
        return new HireReport(minRisk, 2, 6900, 3L, byRisk,
                List.of(new Quote(3, "TS-103", 4, 3, 4200), new Quote(4, "TS-104", 2, 2, 2700)));
    }

    // ---- 4 marks: GET /api/hires/{id}/quote ----

    @Test
    void t4_getQuoteReturnsQuoteJson_m2() throws Exception {
        when(service.quote(3)).thenReturn(new Quote(3, "TS-103", 4, 3, 4200));
        mvc.perform(get("/api/hires/3/quote"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.reference").value("TS-103"))
                .andExpect(jsonPath("$.days").value(4))
                .andExpect(jsonPath("$.riskLevel").value(3))
                .andExpect(jsonPath("$.costPence").value(4200));
    }

    @Test
    void t4_getQuoteUsesThePathVariable_m2() throws Exception {
        when(service.quote(42)).thenReturn(new Quote(42, "Z-42", 1, 1, 77));
        mvc.perform(get("/api/hires/42/quote"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.costPence").value(77));
        verify(service).quote(42L);
    }

    // ---- 5 marks: POST /api/hires/hand with a NewHandToolHire body -> 201 + created hire ----

    @Test
    void t4_postHandReturns201Created_m2() throws Exception {
        when(service.addHandTool(any())).thenReturn(new Stubs.FixedHire(5, "TS-105", 14, 3000, 1));
        mvc.perform(post("/api/hires/hand").contentType(MediaType.APPLICATION_JSON).content(NEW_HIRE_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void t4_postHandPassesBodyAndReturnsCreatedHire_m3() throws Exception {
        when(service.addHandTool(any())).thenReturn(new Stubs.FixedHire(5, "TS-105", 14, 3000, 1));
        mvc.perform(post("/api/hires/hand").contentType(MediaType.APPLICATION_JSON).content(NEW_HIRE_JSON))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.reference").value("TS-105"))
                .andExpect(jsonPath("$.days").value(14));
        verify(service).addHandTool(new NewHandToolHire(5, "TS-105", 14, 300));
    }

    // ---- 5 marks: GET /api/hires/report?minRisk=... (defaults to 1) ----

    @Test
    void t4_reportPassesMinRiskAndReturnsReport_m3() throws Exception {
        when(service.report(2)).thenReturn(report(2));
        mvc.perform(get("/api/hires/report").param("minRisk", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minRisk").value(2))
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.totalPence").value(6900))
                .andExpect(jsonPath("$.highestCostId").value(3))
                .andExpect(jsonPath("$.countByRisk['3']").value(1))
                .andExpect(jsonPath("$.hires[0].id").value(3))
                .andExpect(jsonPath("$.hires[1].costPence").value(2700));
        verify(service).report(2);
    }

    @Test
    void t4_reportMinRiskDefaultsToOne_m2() throws Exception {
        when(service.report(1)).thenReturn(report(1));
        mvc.perform(get("/api/hires/report"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minRisk").value(1));
        verify(service).report(1);
    }

    // ---- 4 marks: DELETE /api/hires/{id} -> 204 No Content ----

    @Test
    void t4_deleteReturns204WithNoBody_m2() throws Exception {
        when(service.returnHire(4)).thenReturn(new Quote(4, "TS-104", 2, 2, 2700));
        mvc.perform(delete("/api/hires/4"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void t4_deleteUsesThePathVariable_m2() throws Exception {
        when(service.returnHire(31)).thenReturn(new Quote(31, "X-31", 1, 1, 5));
        mvc.perform(delete("/api/hires/31")).andExpect(status().is2xxSuccessful());
        verify(service).returnHire(31L);
    }

    // ---- 2 marks: every handler delegates to the service (no business logic in the controller) ----

    @Test
    void t4_controllerDelegatesAllLogicToService_m2() throws Exception {
        when(service.quote(8)).thenReturn(new Quote(8, "D-8", 1, 1, 1));
        when(service.report(3)).thenReturn(report(3));
        when(service.returnHire(9)).thenReturn(new Quote(9, "D-9", 1, 1, 1));
        when(service.addHandTool(any())).thenReturn(new Stubs.FixedHire(6, "D-6", 1, 1, 1));
        mvc.perform(get("/api/hires/8/quote")).andExpect(status().isOk());
        mvc.perform(get("/api/hires/report?minRisk=3")).andExpect(status().isOk());
        mvc.perform(delete("/api/hires/9")).andExpect(status().is2xxSuccessful());
        mvc.perform(post("/api/hires/hand").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":6,\"reference\":\"D-6\",\"days\":1,\"dailyRatePence\":1}"))
                .andExpect(status().is2xxSuccessful());
        verify(service).quote(8L);
        verify(service).report(3);
        verify(service).returnHire(9L);
        verify(service).addHandTool(new NewHandToolHire(6, "D-6", 1, 1));
        SourceScan.assertNotMentioned(CONTROLLER_SRC, "Business logic belongs in HireService; the controller only delegates.",
                "HireRepository", "costPence(", "riskLevel(", "Comparator", "sorted(", "new HandToolHire", "throw new");
    }
}
