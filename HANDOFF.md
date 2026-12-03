# HANDOFF — OOP-practice

_Update this file at the end of every session. Overwrite the top three sections, and append to the log._

**Last updated:** 2026-12-03

## Current state
- The LBP was postponed: the student sat in the hall for 2 hours and it didn't run. It is now on **2026-12-04**. The student has done all the drills, P1–P3 and M1.
- **New: the M2 mock, Tool Hire** (`mock-papers/M2-toolhire`, with marking in `marking/m2` and the mirror in `papers/m2.md`).
  - It targets the gaps found in the committed M1 attempt: block and overflow arithmetic, duplicate checks, and `@RequestParam(defaultValue)`.
  - It adds a filtered report with a `TreeMap` count per group, and `DELETE` → 204.
  - Verified with `marking/Mark.java`: the model solution scores 100/100 and the untouched starter scores 0/100.
  - The model solution is in `.staging/solutions/M2-toolhire/` (gitignored). There is no longer a `solutions` branch, locally or on the remote.
  - It isn't committed yet. `PAPER.pdf` isn't built because `scripts/pdf/node_modules` is missing. Run `npm ci` in `scripts/pdf`, then `bash scripts/build-pdfs.sh`.
- **JDK 17 is no longer installed.** Only `C:\Program Files\Java\jdk-26.0.2` (and a JRE 8) is present. Builds work on JDK 26, because the pom sets `java.version` 17.
  - On JDK 26, Mockito (`@MockBean`) needs `-Dnet.bytebuddy.experimental=true`. `Mark.java` now passes `-DargLine=-Dnet.bytebuddy.experimental=true` to Maven.
- This work skipped SpecClaw because of the exam deadline.

## Next steps
1. The student sits M2 timed (100 min), then runs `marking\mark.cmd m2 mock-papers\M2-toolhire`.
2. After the exam:
   - commit M2
   - recreate the `solutions` branch with the staged files
   - build `PAPER.pdf`
   - fix the JDK path in `CLAUDE.md`

## Open questions
- Whether to restore a `solutions` branch, or keep model answers only in `.staging/`.

## Session log
- **2026-11-09:** Design agreed. Created the folder and set up SpecClaw. Wrote the proposal, spec, design and tasks. Built T1 and T2 myself; T3–T8 were built by parallel subagents and integrated. Wrote the README. Selfcheck is green, and verify has started.
- **2026-11-09 (later):** Verify PASS, PR #1 merged, change archived, tagged `lbp-pack-v1`.
- **2026-12-03:** The exam was postponed to 2026-12-04. Built the M2 Tool Hire mock: starter, marking tests and a staged solution. Verified 100/0. Patched `Mark.java` for JDK 26 + Mockito.
