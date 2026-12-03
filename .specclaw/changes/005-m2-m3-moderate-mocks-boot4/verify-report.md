# Verification Report: 005-m2-m3-moderate-mocks-boot4

**Verified:** 2026-12-04 · **Verdict:** PASS (7/7 acceptance criteria)

## Acceptance criteria
- ✅ **AC-1:** the M2 and M3 starters compile under JDK 25 (selfcheck). The poms use Boot 4.1.1, java 25, starter-webmvc(+test) and springdoc 3.1.1. The T1/T2 agents smoke-checked Swagger: `/swagger-ui.html` returns 302 to `/swagger-ui/index.html` (200), and `/v3/api-docs` returns 200.
- ✅ **AC-2:** the marks sum to 18/22/20/20/20 in both papers (counted by hand, and Mark.java exits 0). The sub-task splits match the paper.
- ✅ **AC-3:** both m2 and m3 solutions score 100/100, and both untouched starters score 0/100 (selfcheck, via Mark.java with an auto-detected JDK 25).
- ✅ **AC-4:** every number in both papers' tables, worked examples and Section C was recomputed by hand. Each matches the solution code and the SectionCTest assertions. The figures checked:
  - **M2:** 28/48/22/12; plans [3,1]/[2], [3,2]/[1], [3]/[2] and [3,2,4]/[1].
  - **M3:** 540/630/1890/1400; the weight skip, the deck skip, the hazardous exclusion, and DELETE + replan [2,4,1].
- ✅ **AC-5:** `PAPER.pdf` is rebuilt for both papers and the PDF check passes 605/605. `papers/m2.md` and `papers/m3.md` are synced.
- ✅ **AC-6:** `solutions` contains the branch and differs from it only in `src/main` (selfcheck AC-10). SELFCHECK OK: 61 PASS, 0 FAIL, and m1 and p1–p3 are unchanged.
- ✅ **AC-7:** each paper adds exactly one new class (DjSet / Lorry). The plan/load services contain no `instanceof` and no concrete-type check. Task2Test runs SourceScan and a third-subclass stub.

## Conventions
Every convention holds:
- no records, no dto package
- request classes have a no-arg constructor + setters
- `GlobalExceptionHandler` + `ErrorResponse`, port 8080
- TODOs are named `m2-…`/`m3-…`, and starter bodies throw `UnsupportedOperationException`
- the papers state JDK 25 + Boot 4.1.1, 110+10, and "not a prediction"

## Issues found → fixed before the PR
1. M2's Section C did not have the "fresh start (seed data only)" and restart-after-POST notes that M3 has. **Added both.**
2. The order of `skipped` was implicit. **Added "`skipped` lists IDs in the order they were considered"** to Task 2.3 in M2 and M3.

After both fixes, the PDFs were rebuilt (605/605 PASS) and the site papers re-synced.

## Observations (no action)
- A missing required `budget`/`deckCm` parameter gets Spring's own 400, not an `ErrorResponse`. No test depends on it.
- The starters carry unused imports, as hints.

## Test results
`bash scripts/selfcheck.sh` → SELFCHECK OK (exit 0).
