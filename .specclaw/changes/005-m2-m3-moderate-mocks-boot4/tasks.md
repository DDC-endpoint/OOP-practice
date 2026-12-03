# Tasks: M2 + M3 moderate mocks on the real exam stack

**Change:** 005-m2-m3-moderate-mocks-boot4
**Created:** 2026-12-04
**Total Tasks:** 4

## Summary

Two papers are built in parallel, alongside the marker, selfcheck and docs, and then integrated. Work in the worktree `D:\OOP-wt005` (branch `specclaw/005-m2-m3-moderate-mocks-boot4`) and commit with explicit pathspecs.

## Tasks

### Wave 1 — papers + marker in parallel

- [x] `T1` — Build M2 Festival Stage Power Planner (starter, marking, paper, staged solution)
  - Files: mock-papers/M2-festival-power/**, marking/m2/**
  - Estimate: large
  - Kind: impl
  - Notes: FR-1, FR-3, FR-4. Order of work: solution → marking tests green at 100 under JDK 25 → PAPER.md and requests.http with numbers from the real output → stage the solution in .staging/solutions/ → revert to the starter → check the starter scores ≤ 20.
- [x] `T2` — Build M3 Ferry Deck Loader (starter, marking, paper, staged solution)
  - Files: mock-papers/M3-ferry-deck/**, marking/m3/**
  - Estimate: large
  - Kind: impl
  - Notes: FR-2, FR-3, FR-4. Same order of work as T1.
- [x] `T3` — Mark.java m2/m3 + JDK 25 lookup; selfcheck PAPERS; README + context.md
  - Files: marking/Mark.java, scripts/selfcheck.sh, README.md, .specclaw/context.md
  - Estimate: small
  - Kind: config

### Wave 2 — integrate

- [x] `T4` — PDFs, sync papers, commit, solutions branch, mark both sides, selfcheck
  - Files: mock-papers/M2-festival-power/PAPER.pdf, mock-papers/M3-ferry-deck/PAPER.pdf, papers/m2.md, papers/m3.md
  - Estimate: medium
  - Kind: config
  - Depends: T1, T2, T3

---

## Legend

- `[ ]` Pending
- `[~]` In Progress
- `[x]` Complete
- `[!]` Failed
