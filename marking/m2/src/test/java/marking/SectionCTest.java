package marking;

import edu.practice.festival.FestivalApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * M2 Section C – six functional checks against the running app [20 marks].
 * The app is started on a random port and called over real HTTP, like Swagger UI does.
 * Each test gets a fresh app (and so a fresh in-memory repository).
 */
@SpringBootTest(classes = FestivalApplication.class, webEnvironment = RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SectionCTest {

    static final HttpClient HTTP = HttpClient.newHttpClient();
    static final JsonMapper JSON = JsonMapper.builder().build();

    @LocalServerPort
    int port;

    // C1 [3] – BandAct 1 draws 28 power units with priority 1; BandAct 2 draws 48 with priority 4.
    @Test
    void c1_bandAct1Draws28WithPriority1_m3() {
        assertEquals(28L, power(1), "act 1: 50 min = 4 started blocks -> 3 x 4 + 6 x 2 + 4");
        assertEquals(48L, power(2), "act 2: 90 min = 6 blocks -> 3 x 6 + 6 x 4 + 6");
        Map<String, Object> all = plan("/acts/plan?budget=1000&maxSlots=10");
        assertEquals(1L, num(line(all, 1), "priority"));
        assertEquals(4L, num(line(all, 2), "priority"));
        assertEquals("BandAct", line(all, 1).get("type"));
    }

    // C2 [3] – DjSet 3 draws 22 power units with priority 5.
    @Test
    void c2_djSet3Draws22WithPriority5_m3() {
        assertEquals(22L, power(3), "act 3: 45 min = 5 started blocks -> 2 x 5 + 5 x 2 + 2");
        Map<String, Object> all = plan("/acts/plan?budget=1000&maxSlots=10");
        assertEquals(5L, num(line(all, 3), "priority"));
        assertEquals("DjSet", line(all, 3).get("type"));
        assertEquals(22L, num(line(all, 3), "powerUnits"));
    }

    // C3 [3] – budget=60 selects [3,1], skips [2], uses 50 and leaves 10.
    @Test
    void c3_budget60SelectsThreeAndOneSkipsTwo_m3() {
        Map<String, Object> p = plan("/acts/plan?budget=60");
        assertEquals(List.of(3L, 1L), selectedIds(p));
        assertEquals(List.of(2L), longs(p.get("skipped")), "act 2 (48) does not fit the 38 left");
        assertEquals(60L, num(p, "budget"));
        assertEquals(50L, num(p, "powerUsed"));
        assertEquals(10L, num(p, "powerRemaining"));
        Map<String, Object> small = plan("/acts/plan?budget=30");
        assertEquals(List.of(3L), selectedIds(small), "only act 3 (22) fits 30");
        assertEquals(List.of(2L, 1L), longs(small.get("skipped")));
        assertEquals(8L, num(small, "powerRemaining"));
    }

    // C4 [3] – the slot cap and minPriority: budget=100&maxSlots=2 skips [1]; minPriority=2 drops act 1 from both lists.
    @Test
    void c4_slotCapAndMinPriorityFilter_m3() {
        Map<String, Object> capped = plan("/acts/plan?budget=100&maxSlots=2");
        assertEquals(List.of(3L, 2L), selectedIds(capped));
        assertEquals(List.of(1L), longs(capped.get("skipped")), "act 1 fits the 30 left, but both slots are taken");
        assertEquals(70L, num(capped, "powerUsed"));
        assertEquals(30L, num(capped, "powerRemaining"));
        Map<String, Object> filtered = plan("/acts/plan?budget=60&minPriority=2");
        assertEquals(List.of(3L), selectedIds(filtered));
        assertEquals(List.of(2L), longs(filtered.get("skipped")), "act 1 (priority 1) is in neither list");
        Map<String, Object> encoreOnly = plan("/acts/plan?budget=100&minPriority=5");
        assertEquals(List.of(3L), selectedIds(encoreOnly));
        assertEquals(List.of(), longs(encoreOnly.get("skipped")));
        assertEquals(plan("/acts/plan?budget=60&maxSlots=3&minPriority=0"), plan("/acts/plan?budget=60"),
                "omitting maxSlots and minPriority must equal maxSlots=3&minPriority=0");
    }

    // C5 [4] – unknown ID -> 404 NOT_FOUND; bad plan parameters -> 400 BAD_REQUEST.
    @Test
    void c5_unknownIdGives404AndBadPlanGives400_m2() {
        for (String url : new String[]{"/acts/999/power", "/acts/77/power"}) {
            Res r = get(url);
            assertEquals(404, r.status, url);
            assertEquals("NOT_FOUND", r.map().get("code"), url);
            assertNotNull(r.map().get("message"), url);
        }
        for (String url : new String[]{"/acts/plan?budget=0", "/acts/plan?budget=-5",
                "/acts/plan?budget=60&maxSlots=0", "/acts/plan?budget=60&minPriority=6"}) {
            Res r = get(url);
            assertEquals(400, r.status, url);
            assertEquals("BAD_REQUEST", r.map().get("code"), url);
        }
    }

    // C5 [4] (cont.) – invalid or duplicate POST -> 400 BAD_REQUEST, and nothing is stored.
    @Test
    void c5_invalidOrDuplicatePostGives400_m2() {
        List<Map<String, Object>> bad = List.of(
                body(5, 9, 1, 1, false),
                body(5, 30, 1, 9, false),
                body(5, 30, 51, 1, false),
                body(0, 30, 1, 1, false),
                body(1, 30, 1, 1, false),
                body(3, 60, 0, 2, true));
        for (Map<String, Object> b : bad) {
            Res r = post("/acts/dj", b);
            assertEquals(400, r.status, "POST " + b);
            assertEquals("BAD_REQUEST", r.map().get("code"), "POST " + b);
        }
        assertEquals(List.of(1L, 2L, 3L), listedIds(), "nothing invalid may be stored");
        assertEquals(28L, power(1), "a duplicate must not replace act 1");
        assertEquals(22L, power(3), "a duplicate must not replace act 3");
    }

    // C6 [4] – a valid POST returns 201 with the created DjSet.
    @Test
    void c6_validPostReturns201_m2() {
        Res r = post("/acts/dj", body(4, 30, 1, 1, false));
        assertEquals(201, r.status);
        assertEquals(4L, num(r.map(), "id"));
        assertEquals("DjSet", r.map().get("type"));
        assertEquals(1L, num(r.map(), "decks"));
        assertEquals(false, r.map().get("encore"));
        Res other = post("/acts/dj", body(5, 61, 3, 2, true));
        assertEquals(201, other.status);
        assertEquals(27L, power(5), "61 min = 7 started blocks -> 14 + 10 + 3");
    }

    // C6 [4] (cont.) – the new set is listed and planned: budget=120 selects [3,2,4] and skips [1] on the slot cap.
    @Test
    void c6_postedSetIsListedAndPlanned_m2() {
        assertEquals(201, post("/acts/dj", body(4, 30, 1, 1, false)).status);
        assertEquals(List.of(1L, 2L, 3L, 4L), listedIds(), "GET /acts must include 4");
        assertEquals(12L, power(4), "30 min = 3 blocks -> 2 x 3 + 5 x 1 + 1");
        Map<String, Object> p = plan("/acts/plan?budget=120");
        assertEquals(List.of(3L, 2L, 4L), selectedIds(p));
        assertEquals(List.of(1L), longs(p.get("skipped")), "act 1 fits the 38 left, but the 3 slots are full");
        assertEquals(82L, num(p, "powerUsed"));
        assertEquals(38L, num(p, "powerRemaining"));
        Map<String, Object> four = plan("/acts/plan?budget=120&maxSlots=4");
        assertEquals(List.of(3L, 2L, 4L, 1L), selectedIds(four));
        assertEquals(110L, num(four, "powerUsed"));
        assertEquals(10L, num(four, "powerRemaining"));
    }

    // ---- helpers ----

    record Res(int status, Object json) {
        @SuppressWarnings("unchecked")
        Map<String, Object> map() {
            assertTrue(json instanceof Map, "expected a JSON object, got " + json);
            return (Map<String, Object>) json;
        }
    }

    Res get(String path) {
        return send(HttpRequest.newBuilder(uri(path)).GET().build());
    }

    Res post(String path, Map<String, Object> body) {
        return send(HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)))
                .build());
    }

    URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    static Res send(HttpRequest request) {
        try {
            HttpResponse<String> r = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            String text = r.body();
            Object json = text == null || text.isBlank() ? null : JSON.readValue(text, Object.class);
            return new Res(r.statusCode(), json);
        } catch (Exception e) {
            throw new AssertionError(request.method() + " " + request.uri() + " failed: " + e, e);
        }
    }

    long power(long id) {
        Res r = get("/acts/" + id + "/power");
        assertEquals(200, r.status, "GET /acts/" + id + "/power");
        return num(r.map(), "powerUnits");
    }

    Map<String, Object> plan(String url) {
        Res r = get(url);
        assertEquals(200, r.status, url);
        return r.map();
    }

    @SuppressWarnings("unchecked")
    List<Long> listedIds() {
        Res r = get("/acts");
        assertEquals(200, r.status, "GET /acts");
        return ((List<Map<String, Object>>) r.json).stream().map(a -> num(a, "id")).sorted().toList();
    }

    static Map<String, Object> body(long id, int durationMin, int crew, int decks, boolean encore) {
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("id", id);
        b.put("durationMin", durationMin);
        b.put("crew", crew);
        b.put("decks", decks);
        b.put("encore", encore);
        return b;
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> line(Map<String, Object> plan, long id) {
        for (Map<String, Object> l : (List<Map<String, Object>>) plan.get("selected")) {
            if (num(l, "id") == id) return l;
        }
        fail("act " + id + " is not in selected: " + plan.get("selected"));
        return null;
    }

    @SuppressWarnings("unchecked")
    static List<Long> selectedIds(Map<String, Object> plan) {
        return ((List<Map<String, Object>>) plan.get("selected")).stream().map(l -> num(l, "id")).toList();
    }

    @SuppressWarnings("unchecked")
    static List<Long> longs(Object list) {
        assertNotNull(list, "missing JSON list");
        return ((List<Object>) list).stream().map(n -> ((Number) n).longValue()).toList();
    }

    static long num(Map<?, ?> map, String key) {
        Object v = map.get(key);
        assertNotNull(v, "missing JSON field '" + key + "'");
        return ((Number) v).longValue();
    }
}
