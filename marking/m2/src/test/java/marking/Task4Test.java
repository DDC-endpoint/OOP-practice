package marking;

import edu.practice.festival.FestivalApplication;
import edu.practice.festival.model.NewDjSet;
import edu.practice.festival.model.PlanLine;
import edu.practice.festival.model.StagePlan;
import edu.practice.festival.service.PlanService;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * M2 Task 4 – REST endpoints [20 marks].
 * PlanService is replaced by a Mockito mock (@MockitoBean, Spring Boot 4), so these marks are about
 * YOUR controller only (mapping, @PathVariable, @RequestParam defaults, @RequestBody, 201) and not your Task 1-3 logic.
 */
@SpringBootTest(classes = FestivalApplication.class)
@AutoConfigureMockMvc
class Task4Test {

    static final String CONTROLLER_SRC = "src/main/java/edu/practice/festival/controller/ActController.java";
    static final String NEW_DJ_JSON = "{\"id\":4,\"durationMin\":30,\"crew\":1,\"decks\":1,\"encore\":false}";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    PlanService service;

    /** NewDjSet is a plain class (no equals), so match the JSON body field by field. */
    static NewDjSet bodyIs(long id, int durationMin, int crew, int decks, boolean encore) {
        return argThat(b -> b != null && b.getId() == id && b.getDurationMin() == durationMin
                && b.getCrew() == crew && b.getDecks() == decks && b.isEncore() == encore);
    }

    static StagePlan plan(int budget) {
        return new StagePlan(budget, 70, budget - 70,
                List.of(new PlanLine(3, "DjSet", 5, 22), new PlanLine(2, "BandAct", 4, 48)), List.of(1L));
    }

    // ---- 4.1 [5 marks]: GET /acts/{id}/power -> {"powerUnits":n} ----

    @Test
    void t4_getPowerReturnsPowerUnitsJson_m3() throws Exception {
        when(service.power(1)).thenReturn(28);
        mvc.perform(get("/acts/1/power"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.powerUnits").value(28));
        when(service.power(3)).thenReturn(22);
        mvc.perform(get("/acts/3/power"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.powerUnits").value(22));
    }

    @Test
    void t4_getPowerUsesThePathVariable_m2() throws Exception {
        when(service.power(42)).thenReturn(77);
        mvc.perform(get("/acts/42/power"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.powerUnits").value(77));
        verify(service).power(42L);
    }

    // ---- 4.2 [5 marks]: POST /acts/dj with a NewDjSet body -> 201 + the created act ----

    @Test
    void t4_postDjReturns201Created_m2() throws Exception {
        when(service.addDj(any())).thenReturn(new Stubs.FixedAct(4, 12, 2));
        mvc.perform(post("/acts/dj").contentType(MediaType.APPLICATION_JSON).content(NEW_DJ_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void t4_postDjPassesBodyAndReturnsCreatedAct_m3() throws Exception {
        when(service.addDj(any())).thenReturn(new Stubs.FixedAct(4, 12, 2));
        mvc.perform(post("/acts/dj").contentType(MediaType.APPLICATION_JSON).content(NEW_DJ_JSON))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.type").value("FixedAct"));
        verify(service).addDj(bodyIs(4, 30, 1, 1, false));
    }

    // ---- 4.3 [10 marks]: GET /acts/plan?budget=&maxSlots=&minPriority= (defaults 3 and 0) ----

    @Test
    void t4_planPassesAllThreeParams_m3() throws Exception {
        when(service.plan(150, 2, 3)).thenReturn(plan(150));
        mvc.perform(get("/acts/plan").param("budget", "150").param("maxSlots", "2").param("minPriority", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budget").value(150));
        verify(service).plan(150, 2, 3);
    }

    @Test
    void t4_planReturnsStagePlanJson_m2() throws Exception {
        when(service.plan(100, 2, 0)).thenReturn(plan(100));
        mvc.perform(get("/acts/plan?budget=100&maxSlots=2&minPriority=0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budget").value(100))
                .andExpect(jsonPath("$.powerUsed").value(70))
                .andExpect(jsonPath("$.powerRemaining").value(30))
                .andExpect(jsonPath("$.selected[0].id").value(3))
                .andExpect(jsonPath("$.selected[0].type").value("DjSet"))
                .andExpect(jsonPath("$.selected[0].priority").value(5))
                .andExpect(jsonPath("$.selected[1].powerUnits").value(48))
                .andExpect(jsonPath("$.skipped[0]").value(1));
    }

    @Test
    void t4_planDefaultsMaxSlots3AndMinPriority0_m3() throws Exception {
        when(service.plan(60, 3, 0)).thenReturn(plan(60));
        mvc.perform(get("/acts/plan?budget=60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budget").value(60));
        verify(service).plan(60, 3, 0);
        when(service.plan(80, 3, 2)).thenReturn(plan(80));
        mvc.perform(get("/acts/plan?budget=80&minPriority=2")).andExpect(status().isOk());
        verify(service).plan(80, 3, 2);
        when(service.plan(90, 1, 0)).thenReturn(plan(90));
        mvc.perform(get("/acts/plan?budget=90&maxSlots=1")).andExpect(status().isOk());
        verify(service).plan(90, 1, 0);
    }

    // ---- 4.3 (cont.): every handler delegates to the service (no business logic in the controller) ----

    @Test
    void t4_controllerDelegatesAllLogicToService_m2() throws Exception {
        when(service.power(8)).thenReturn(1);
        when(service.plan(75, 3, 0)).thenReturn(plan(75));
        when(service.addDj(any())).thenReturn(new Stubs.FixedAct(6, 27, 5));
        mvc.perform(get("/acts/8/power")).andExpect(status().isOk());
        mvc.perform(get("/acts/plan?budget=75")).andExpect(status().isOk());
        mvc.perform(post("/acts/dj").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":6,\"durationMin\":61,\"crew\":3,\"decks\":2,\"encore\":true}"))
                .andExpect(status().is2xxSuccessful());
        verify(service).power(8L);
        verify(service).plan(75, 3, 0);
        verify(service).addDj(bodyIs(6, 61, 3, 2, true));
        SourceScan.assertNotMentioned(CONTROLLER_SRC, "Business logic belongs in PlanService; the controller only delegates.",
                "ActRepository", "powerUnits(", "priority(", "Comparator", "sorted(", "new DjSet", "throw new");
    }
}
