# Proposal: M2 + M3 moderate mocks on the real exam stack

**Created:** 2026-12-04
**Status:** 🟡 Draft

## Problem

The OOP LBP was postponed and is now on **5 Dec 2026**. The student has sat M1 (98/100) and wants two more timed mocks for the morning of the exam. The mocks should be shaped like the module's MODERATE mock (Emergency Dispatch) and be slightly harder. The pack has only one mock in the module mock's conventions (M1), and that mock is on Boot 3.3.5 + JDK 17. The real exam is on Spring Boot 4.1.1 + JDK 25.

## Proposed Solution

Two new mock papers, each modelled task-for-task on the module mock: 18/22/20/20 + Section C 20 = 100 marks, 120 minutes, exactly one new class, and the same conventions (`controller/exception/model/repository/service`, no records, no dto, `GlobalExceptionHandler` + `ErrorResponse`, port 8080, Swagger UI).

- **M2 · Festival Stage Power Planner.** An abstract `Act` with `BandAct` (supplied, incomplete) and `DjSet` (student creates it). Integer kW-units with a ceiling-division term. Greedy power budget with a **max-slots cap** and a three-key sort.
- **M3 · Ferry Deck Loader.** An abstract `Vehicle` with `Car` (supplied, incomplete) and `Lorry` (student creates it). **Two capacity constraints** (deck metres and tonnes), both checked in the greedy loop. A `DELETE /vehicles/{id}` endpoint (204/404) replaces one of the simpler GETs.

"Slightly harder" means:
- one more edge case per task: ceiling division, two constraints or a slot cap, a 3-key sort with a boolean or string tie-break, and `multiplyExact`/`addExact`/`toIntExact`
- validation of a query parameter, not only of the body
- still exactly one new class, and the same mark shape

Each paper ships:
- `mock-papers/M2-festival-power/` and `mock-papers/M3-ferry-deck/`: a Boot **4.1.1** starter, `java.version` 25, `spring-boot-starter-webmvc` + `-webmvc-test`, springdoc 3.x, the Maven wrapper, `PAPER.md`/`PAPER.pdf`, `requests.http`
- `papers/m2.md` and `papers/m3.md`, synced for the future site
- `marking/m2/` and `marking/m3/`: hidden JUnit marking tests, named `_m<N>`, out of 100
- `Mark.java` changes: treat `m2`/`m3` like `m1` (Section C), and run their Maven wrapper with JDK 25. The marker finds JDK 25 under `C:\Program Files\Eclipse Adoptium\jdk-25*` or uses `JAVA25_HOME`.
- model answers on the `solutions` branch, scoring **100/100** with the marker
- a README section "M2 / M3 (real exam stack)", with the run and mark commands

## Scope

### In Scope
- the M2 and M3 papers, starters, marking tests, model answers and PDFs
- the `Mark.java` m2/m3 + JDK 25 support
- the README and `papers/` sync
- making `scripts/selfcheck.sh` aware of m2/m3, if it enumerates the papers

### Out of Scope
- the explainer video (separate, untracked)
- the drills reset (already done: the student's work is on the local branch `backup/my-attempts-2026-12-04`, never pushed)
- moving M1 or the drills to Boot 4
- new drills

## Impact

- **Size:** bounded. It adds two papers in the existing M1 pattern and extends the existing marker. No new subsystem.
- **Files affected:** ~60 (two Maven projects + marking + model answers)
- **Complexity:** medium
- **Risk:** medium. Boot 4 moves test packages (`org.springframework.boot.webmvc.test.autoconfigure`) and uses Jackson 3. Marking tests must be proven green on the model answer under JDK 25 and red on the blank starter.

## Open Questions

- Party panel: skipped (exam tomorrow; the review time is better spent on verify).
- Deadline: the student needs the papers tonight so they can sit them in the morning. Build both papers in parallel.

---

**To proceed:** Review this proposal and approve to begin planning.
