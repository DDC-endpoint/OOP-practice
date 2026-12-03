package marking;

import edu.practice.ferry.FerryApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * M3 Section C – six functional checks against the running app [20 marks].
 * Real HTTP calls (java.net.http.HttpClient) to the app on a random port; JSON is read with Jackson 3 (Boot 4's default).
 * Every test starts from the seed data (2 Cars + your Lorry 3), because POST and DELETE change the state.
 */
@SpringBootTest(classes = FerryApplication.class, webEnvironment = RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SectionCTest {

    static final HttpClient HTTP = HttpClient.newHttpClient();
    static final ObjectMapper JSON = new ObjectMapper();

    @LocalServerPort
    int port;

    record Reply(int status, Object body) {
        @SuppressWarnings("unchecked")
        Map<String, Object> map() { return (Map<String, Object>) body; }
    }

    // C1 (3) – Car 1 needs 540 cm of deck (1,320 kg = 3 started 500 kg blocks) and Car 2 needs 630 cm.
    @Test
    void c1_carDeckLengthsRoundUpStartedBlocks_m3() {
        assertEquals(540L, deck(1), "Car 1: 450 + 60 + 10 x 3");
        assertEquals(630L, deck(2), "Car 2: 520 + 60 + 10 x 5");
        Map<String, Object> all = load("/vehicles/load?deckCm=5000&maxWeightKg=25000");
        assertEquals(List.of(3L, 2L, 1L), selectedIds(all), "everything fits in 5,000 cm / 25,000 kg");
        assertEquals(List.of(5L, 4L, 2L), field(all, "priority"), "Lorry 3 = 5, Car 2 (blue badge) = 4, Car 1 (5 passengers) = 2");
    }

    // C2 (3) – Lorry 3 needs 1,890 cm, is listed as type Lorry with priority 5 and boards first.
    @Test
    void c2_lorryDeckLengthAndPriority_m3() {
        assertEquals(1890L, deck(3), "Lorry 3: 1,650 + 120 + 40 x 3");
        Map<String, Object> plan = load("/vehicles/load?deckCm=3000&maxWeightKg=20000");
        Map<String, Object> first = selected(plan).get(0);
        assertEquals(3L, num(first, "id"));
        assertEquals("Lorry", first.get("type"));
        assertEquals(5L, num(first, "priority"));
        assertEquals(18000L, num(first, "weightKg"));
        Reply r = send("POST", "/vehicles/lorry", "{\"id\":6,\"lengthCm\":2000,\"weightKg\":30000,\"axles\":5,\"hazardousLoad\":true}");
        assertEquals(201, r.status(), "POST lorry 6");
        assertEquals(2320L, deck(6), "Lorry 6: 2,000 + 120 + 40 x 5");
        Map<String, Object> both = load("/vehicles/load?deckCm=5000&maxWeightKg=50000");
        assertEquals(List.of(3L, 6L), selectedIds(both).subList(0, 2), "two priority-5 lorries: the shorter deck (3) first");
    }

    // C3 (3) – deckCm=3000, maxWeightKg=20000: selected [3,1], skipped [2] on weight; 2,430 cm and 19,320 kg used.
    @Test
    void c3_loadSkipsOnWeightWhileDeckRemains_m3() {
        Map<String, Object> p = load("/vehicles/load?deckCm=3000&maxWeightKg=20000");
        assertEquals(List.of(3L, 1L), selectedIds(p));
        assertEquals(List.of(2L), longs(p.get("skipped")));
        assertEquals(3000L, num(p, "deckCm"));
        assertEquals(2430L, num(p, "deckUsed"));
        assertEquals(570L, num(p, "deckRemaining"));
        assertEquals(20000L, num(p, "maxWeightKg"));
        assertEquals(19320L, num(p, "weightUsed"));
        assertEquals(680L, num(p, "weightRemaining"));
        Map<String, Object> light = load("/vehicles/load?deckCm=5000&maxWeightKg=3000");
        assertEquals(List.of(2L), selectedIds(light), "only Car 2 fits 3,000 kg; then Car 1 doesn't fit the 850 kg left");
        assertEquals(List.of(3L, 1L), longs(light.get("skipped")));
        assertEquals(2150L, num(light, "weightUsed"));
    }

    // C4 (3) – deckCm=1100, maxWeightKg=20000, excludeHazardous=true: selected [2], skipped [1], Lorry 3 in neither list.
    //          Without excludeHazardous (default false) Lorry 3 is considered and skipped: skipped [3,1].
    @Test
    void c4_hazardousExclusionAndDefault_m3() {
        Map<String, Object> safe = load("/vehicles/load?deckCm=1100&maxWeightKg=20000&excludeHazardous=true");
        assertEquals(List.of(2L), selectedIds(safe));
        assertEquals(List.of(1L), longs(safe.get("skipped")), "Car 1 (540 cm) doesn't fit the 470 cm left; Lorry 3 is in neither list");
        assertEquals(630L, num(safe, "deckUsed"));
        assertEquals(470L, num(safe, "deckRemaining"));
        assertEquals(2150L, num(safe, "weightUsed"));
        assertEquals(17850L, num(safe, "weightRemaining"));
        Map<String, Object> byDefault = load("/vehicles/load?deckCm=1100&maxWeightKg=20000");
        assertEquals(List.of(2L), selectedIds(byDefault));
        assertEquals(List.of(3L, 1L), longs(byDefault.get("skipped")), "by default the lorry is considered (and skipped on deck)");
        assertEquals(load("/vehicles/load?deckCm=1100&maxWeightKg=20000&excludeHazardous=false"), byDefault,
                "no parameter must equal excludeHazardous=false");
        Map<String, Object> other = load("/vehicles/load?deckCm=5000&maxWeightKg=3500&excludeHazardous=true");
        assertEquals(List.of(2L, 1L), selectedIds(other));
        assertEquals(List.of(), longs(other.get("skipped")));
        assertEquals(30L, num(other, "weightRemaining"));
    }

    // C5 (4) – Unknown ID (GET deck or DELETE) -> 404 NOT_FOUND.
    @Test
    void c5_unknownIdGives404_m2() {
        for (String url : new String[]{"/vehicles/99/deck", "/vehicles/77/deck"}) {
            Reply r = send("GET", url, null);
            assertEquals(404, r.status(), url);
            assertEquals("NOT_FOUND", r.map().get("code"), url);
            assertNotNull(r.map().get("message"));
        }
        Reply d = send("DELETE", "/vehicles/99", null);
        assertEquals(404, d.status(), "DELETE /vehicles/99");
        assertEquals("NOT_FOUND", d.map().get("code"));
        assertEquals(List.of(1L, 2L, 3L), listedIds());
    }

    // C5 (cont.) – Bad load parameters or an invalid/duplicate POST -> 400 BAD_REQUEST, and nothing is stored.
    @Test
    void c5_badInputGives400AndNothingStored_m2() {
        for (String url : new String[]{"/vehicles/load?deckCm=0&maxWeightKg=20000", "/vehicles/load?deckCm=3000&maxWeightKg=-5"}) {
            Reply r = send("GET", url, null);
            assertEquals(400, r.status(), url);
            assertEquals("BAD_REQUEST", r.map().get("code"), url);
        }
        List<String> bad = List.of(
                lorryJson(5, 200, 9500, 2, false),
                lorryJson(5, 1200, 44001, 2, false),
                lorryJson(5, 1200, 9500, 7, false),
                lorryJson(0, 1200, 9500, 2, false),
                lorryJson(2, 1200, 9500, 2, false));
        for (String b : bad) {
            Reply r = send("POST", "/vehicles/lorry", b);
            assertEquals(400, r.status(), "POST " + b);
            assertEquals("BAD_REQUEST", r.map().get("code"), "POST " + b);
        }
        assertEquals(List.of(1L, 2L, 3L), listedIds(), "nothing invalid may be stored");
        assertEquals(630L, deck(2), "the duplicate must not replace Car 2");
    }

    // C6 (4) – POST lorry 4 returns 201; it needs 1,400 cm and joins the plan (skipped [2,4] at 3000/20000).
    @Test
    void c6_postLorryReturns201AndJoinsThePlan_m2() {
        Reply r = send("POST", "/vehicles/lorry", lorryJson(4, 1200, 9500, 2, false));
        assertEquals(201, r.status());
        assertEquals(4L, num(r.map(), "id"));
        assertEquals(9500L, num(r.map(), "weightKg"));
        assertTrue(listedIds().contains(4L), "lorry 4 must be listed by GET /vehicles");
        assertEquals(1400L, deck(4), "1,200 + 120 + 40 x 2");
        Map<String, Object> p = load("/vehicles/load?deckCm=3000&maxWeightKg=20000");
        assertEquals(List.of(3L, 1L), selectedIds(p));
        assertEquals(List.of(2L, 4L), longs(p.get("skipped")), "2 fails on weight, 4 (1,400 cm) on deck");
    }

    // C6 (cont.) – DELETE /vehicles/3 returns 204, then 404; the replan selects [2,4,1] using 2,570 cm and 12,970 kg.
    @Test
    void c6_deleteThenReplan_m2() {
        assertEquals(201, send("POST", "/vehicles/lorry", lorryJson(4, 1200, 9500, 2, false)).status(), "POST lorry 4");
        assertEquals(204, send("DELETE", "/vehicles/3", null).status(), "DELETE /vehicles/3");
        assertEquals(404, send("GET", "/vehicles/3/deck", null).status(), "a deleted vehicle is gone");
        assertEquals(404, send("DELETE", "/vehicles/3", null).status(), "deleting twice -> 404");
        Map<String, Object> p = load("/vehicles/load?deckCm=3000&maxWeightKg=20000");
        assertEquals(List.of(2L, 4L, 1L), selectedIds(p));
        assertEquals(List.of(), longs(p.get("skipped")));
        assertEquals(2570L, num(p, "deckUsed"));
        assertEquals(430L, num(p, "deckRemaining"));
        assertEquals(12970L, num(p, "weightUsed"));
        assertEquals(7030L, num(p, "weightRemaining"));
        assertEquals(204, send("DELETE", "/vehicles/1", null).status(), "DELETE /vehicles/1");
        Map<String, Object> q = load("/vehicles/load?deckCm=1100&maxWeightKg=20000");
        assertEquals(List.of(2L), selectedIds(q));
        assertEquals(List.of(4L), longs(q.get("skipped")));
        assertEquals(List.of(2L, 4L), listedIds());
    }

    // ---- helpers ----

    Reply send(String method, String path, String json) {
        try {
            HttpRequest.Builder b = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
            if (json == null) {
                b.method(method, HttpRequest.BodyPublishers.noBody());
            } else {
                b.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(json));
            }
            HttpResponse<String> r = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString());
            String body = r.body();
            Object parsed = body == null || body.isBlank() ? null : JSON.readValue(body, Object.class);
            return new Reply(r.statusCode(), parsed);
        } catch (Exception e) {
            throw new AssertionError(method + " " + path + " failed: " + e, e);
        }
    }

    long deck(long id) {
        Reply r = send("GET", "/vehicles/" + id + "/deck", null);
        assertEquals(200, r.status(), "GET /vehicles/" + id + "/deck");
        return num(r.map(), "deckCm");
    }

    Map<String, Object> load(String url) {
        Reply r = send("GET", url, null);
        assertEquals(200, r.status(), url);
        return r.map();
    }

    @SuppressWarnings("unchecked")
    List<Long> listedIds() {
        Reply r = send("GET", "/vehicles", null);
        assertEquals(200, r.status(), "GET /vehicles");
        return ((List<Map<String, Object>>) r.body()).stream().map(v -> num(v, "id")).sorted().toList();
    }

    static String lorryJson(long id, int lengthCm, int weightKg, int axles, boolean hazardousLoad) {
        return "{\"id\":" + id + ",\"lengthCm\":" + lengthCm + ",\"weightKg\":" + weightKg
                + ",\"axles\":" + axles + ",\"hazardousLoad\":" + hazardousLoad + "}";
    }

    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> selected(Map<String, Object> plan) {
        Object s = plan.get("selected");
        assertNotNull(s, "missing JSON field 'selected'");
        return (List<Map<String, Object>>) s;
    }

    static List<Long> selectedIds(Map<String, Object> plan) {
        return field(plan, "id");
    }

    static List<Long> field(Map<String, Object> plan, String key) {
        return selected(plan).stream().map(line -> num(line, key)).toList();
    }

    @SuppressWarnings("unchecked")
    static List<Long> longs(Object list) {
        assertNotNull(list, "missing JSON list");
        return ((List<Object>) list).stream().map(n -> ((Number) n).longValue()).toList();
    }

    static long num(Map<?, ?> map, String key) {
        assertNotNull(map, "expected a JSON object");
        Object v = map.get(key);
        assertNotNull(v, "missing JSON field '" + key + "'");
        return ((Number) v).longValue();
    }
}
