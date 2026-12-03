package marking;

import edu.practice.toolhire.ToolHireApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/** M2 Section B – six functional checks against the running app [20 marks]. */
@SpringBootTest(classes = ToolHireApplication.class, webEnvironment = RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SectionBTest {

    @Autowired
    TestRestTemplate rest;

    // 3 – HandToolHire 1 (9 days at 400 p) quotes 2,800 pence with risk 1.
    @Test
    void b1_handToolHire1Quotes2800WithRisk1_m3() {
        Map<String, Object> q = quote(1);
        assertEquals(2800L, num(q, "costPence"));
        assertEquals(1L, num(q, "riskLevel"));
        assertEquals("TS-101", q.get("reference"));
        Map<String, Object> q2 = quote(2);
        assertEquals(1950L, num(q2, "costPence"), "hire 2: 3 days x 650");
        assertEquals(1L, num(q2, "riskLevel"));
    }

    // 3 – PowerToolHire 3 (4 days, 900 p, 1,800 W) quotes 4,200 pence with risk 3.
    @Test
    void b2_powerToolHire3Quotes4200WithRisk3_m3() {
        Map<String, Object> q = quote(3);
        assertEquals(4200L, num(q, "costPence"));
        assertEquals(3L, num(q, "riskLevel"));
        Map<String, Object> q4 = quote(4);
        assertEquals(2700L, num(q4, "costPence"), "hire 4: 2 x 1,200 + 2 blocks x 150");
        assertEquals(2L, num(q4, "riskLevel"));
    }

    // 3 – report?minRisk=1 lists [3,1,4,2], totals 11,650, highest cost 3, counts {1:2, 2:1, 3:1}.
    @Test
    void b3_reportAllHires_m3() {
        Map<String, Object> r = report("/api/hires/report?minRisk=1");
        assertEquals(List.of(3L, 1L, 4L, 2L), hireIds(r));
        assertEquals(4L, num(r, "count"));
        assertEquals(11_650L, num(r, "totalPence"));
        assertEquals(3L, num(r, "highestCostId"));
        Map<?, ?> byRisk = (Map<?, ?>) r.get("countByRisk");
        assertNotNull(byRisk, "missing JSON field 'countByRisk'");
        assertEquals(2L, num(byRisk, "1"));
        assertEquals(1L, num(byRisk, "2"));
        assertEquals(1L, num(byRisk, "3"));
    }

    // 3 – Without minRisk the report uses 1; minRisk=2 and 3 filter; repeated calls are identical.
    @Test
    void b4_reportDefaultsToOneAndFilters_m3() {
        Map<String, Object> byDefault = report("/api/hires/report");
        assertEquals(1L, num(byDefault, "minRisk"));
        assertEquals(report("/api/hires/report?minRisk=1"), byDefault, "no parameter must equal minRisk=1");
        Map<String, Object> two = report("/api/hires/report?minRisk=2");
        assertEquals(List.of(3L, 4L), hireIds(two));
        assertEquals(6900L, num(two, "totalPence"));
        Map<String, Object> three = report("/api/hires/report?minRisk=3");
        assertEquals(List.of(3L), hireIds(three));
        assertEquals(three, report("/api/hires/report?minRisk=3"), "repeat calls must match");
    }

    // 4 – Unknown ID -> 404 NOT_FOUND; bad minRisk or invalid POST -> 400 BAD_REQUEST; nothing invalid stored.
    @Test
    void b5_unknownIdGives404AndBadInputGives400_m2() {
        for (String url : new String[]{"/api/hires/999/quote", "/api/hires/77/quote"}) {
            ResponseEntity<Map> r = rest.getForEntity(url, Map.class);
            assertEquals(HttpStatus.NOT_FOUND, r.getStatusCode(), url);
            assertEquals("NOT_FOUND", r.getBody().get("code"), url);
            assertNotNull(r.getBody().get("message"));
        }
        ResponseEntity<Map> del = rest.exchange("/api/hires/999", HttpMethod.DELETE, null, Map.class);
        assertEquals(HttpStatus.NOT_FOUND, del.getStatusCode(), "DELETE of an unknown hire");
        for (String url : new String[]{"/api/hires/report?minRisk=0", "/api/hires/report?minRisk=4"}) {
            ResponseEntity<Map> r = rest.getForEntity(url, Map.class);
            assertEquals(HttpStatus.BAD_REQUEST, r.getStatusCode(), url);
            assertEquals("BAD_REQUEST", r.getBody().get("code"), url);
        }
        List<Map<String, Object>> bad = List.of(
                body(5, "   ", 3, 100),
                body(5, "TS-105", 0, 100),
                body(5, "TS-105", 61, 100),
                body(5, "TS-105", 3, 0),
                body(0, "TS-105", 3, 100));
        for (Map<String, Object> b : bad) {
            ResponseEntity<Map> r = rest.postForEntity("/api/hires/hand", b, Map.class);
            assertEquals(HttpStatus.BAD_REQUEST, r.getStatusCode(), "POST " + b);
            assertEquals("BAD_REQUEST", r.getBody().get("code"), "POST " + b);
        }
        assertEquals(List.of(1L, 2L, 3L, 4L), listedIds(), "nothing invalid may be stored");
    }

    // 4 (cont.) – A duplicate ID or reference -> 409 CONFLICT, and the original hire is kept.
    @Test
    void b5_duplicatePostGives409Conflict_m2() {
        for (Map<String, Object> b : List.of(body(1, "TS-701", 3, 100), body(9, "ts-103", 3, 100))) {
            ResponseEntity<Map> r = rest.postForEntity("/api/hires/hand", b, Map.class);
            assertEquals(HttpStatus.CONFLICT, r.getStatusCode(), "POST " + b);
            assertEquals("CONFLICT", r.getBody().get("code"), "POST " + b);
            assertNotNull(r.getBody().get("message"));
        }
        assertEquals(List.of(1L, 2L, 3L, 4L), listedIds(), "a duplicate must not be stored");
        assertEquals("TS-101", quote(1).get("reference"), "the duplicate must not replace hire 1");
    }

    // 4 – A valid POST returns 201 and the new hire is quoted and reported; DELETE returns 204 and removes it.
    @Test
    void b6_validPostReturns201AndIsReported_m2() {
        ResponseEntity<Map> r = rest.postForEntity("/api/hires/hand", body(5, " ts-105 ", 14, 300), Map.class);
        assertEquals(HttpStatus.CREATED, r.getStatusCode());
        assertEquals(5L, num(r.getBody(), "id"));
        Map<String, Object> q = quote(5);
        assertEquals(3000L, num(q, "costPence"), "14 days = 2 weeks = 10 billable x 300");
        assertEquals("TS-105", q.get("reference"), "stored trimmed and upper case");
        Map<String, Object> rep = report("/api/hires/report");
        assertEquals(List.of(3L, 5L, 1L, 4L, 2L), hireIds(rep));
        assertEquals(14_650L, num(rep, "totalPence"));
    }

    @Test
    void b6_deleteReturns204AndRemovesTheHire_m2() {
        ResponseEntity<String> del = rest.exchange("/api/hires/4", HttpMethod.DELETE, null, String.class);
        assertEquals(HttpStatus.NO_CONTENT, del.getStatusCode());
        assertEquals(List.of(1L, 2L, 3L), listedIds());
        assertEquals(HttpStatus.NOT_FOUND, rest.getForEntity("/api/hires/4/quote", Map.class).getStatusCode());
        Map<String, Object> rep = report("/api/hires/report?minRisk=2");
        assertEquals(List.of(3L), hireIds(rep));
        assertEquals(4200L, num(rep, "totalPence"));
    }

    // ---- helpers ----

    Map<String, Object> quote(long id) {
        ResponseEntity<Map> r = rest.getForEntity("/api/hires/" + id + "/quote", Map.class);
        assertEquals(HttpStatus.OK, r.getStatusCode(), "GET /api/hires/" + id + "/quote");
        return r.getBody();
    }

    Map<String, Object> report(String url) {
        ResponseEntity<Map> r = rest.getForEntity(url, Map.class);
        assertEquals(HttpStatus.OK, r.getStatusCode(), url);
        return r.getBody();
    }

    List<Long> listedIds() {
        List<Map<String, Object>> hires = rest.getForObject("/api/hires", List.class);
        return hires.stream().map(h -> num(h, "id")).sorted().toList();
    }

    static Map<String, Object> body(long id, String reference, int days, int dailyRatePence) {
        Map<String, Object> b = new HashMap<>();
        b.put("id", id);
        b.put("reference", reference);
        b.put("days", days);
        b.put("dailyRatePence", dailyRatePence);
        return b;
    }

    @SuppressWarnings("unchecked")
    static List<Long> hireIds(Map<String, Object> report) {
        Object hires = report.get("hires");
        assertNotNull(hires, "missing JSON field 'hires'");
        return ((List<Map<String, Object>>) hires).stream().map(q -> num(q, "id")).toList();
    }

    static long num(Map<?, ?> map, String key) {
        Object v = map.get(key);
        assertNotNull(v, "missing JSON field '" + key + "'");
        return ((Number) v).longValue();
    }
}
