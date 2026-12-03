# Proposal: Add the friend's Tool Hire mock (PR #6) as M4

**Created:** 2026-12-04
**Status:** ✅ Approved. The user chose "Only Tool Hire, as M4" when asked how to resolve PR #6.

## Problem
A friend opened PR #6 (from the fork `Yevan-0/OOP-practice`). It conflicts with `main`:
- It's based on `e6d370a`, which is before changes 003–005.
- It mixes in their drill and paper answers, which would put solutions on `main` and break the blank starters.
- It reformats every `LESSON.md` with IntelliJ, without changing the content.
- Its new Tool Hire mock uses the id `m2`, which clashes with our M2.

## Proposed Solution
On a new branch from `main`, take only the Tool Hire mock and rename it to **M4**:
- `mock-papers/M4-toolhire`, `marking/m4` and `papers/m4.md`, with the id and the paths updated
- wire it into `Mark.java`, `mark.cmd`, the selfcheck compile list and the README
- keep the friend's `-Dnet.bytebuddy.experimental=true` argLine, so Mockito runs on JDK 26

Their answers, the reformatting and their `HANDOFF.md` and M1/P1/P2 edits are dropped.

## Scope
- **In:** the M4 starter, marking, paper, PDF and site file, plus the marker, selfcheck and README wiring.
- **Out:**
  - a model answer, because none was in the PR (their staged solution is gitignored on their side)
  - converting M4 to the module mock's conventions: it keeps the older `dto`/records, 100-min, Section A/B format
  - the friend's drill answers and lesson reformatting

## Impact
- **Size:** bounded. It adds one paper in the existing pattern.
- **Files:** ~35. **Complexity:** small. **Risk:** low. M4 is excluded from selfcheck's 100/100 solution check until a model answer exists.

## Open Questions
- Should someone write an M4 model answer later? The friend has one in their local `.staging`.
