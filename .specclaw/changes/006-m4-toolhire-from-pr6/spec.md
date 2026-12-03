# Spec: Add the friend's Tool Hire mock (PR #6) as M4

**Change:** 006-m4-toolhire-from-pr6 · **Size:** bounded

## Requirements
- **FR-1.** Copy the friend's `mock-papers/M2-toolhire` and `marking/m2` from PR #6 (commit `pr6-friend`) to `mock-papers/M4-toolhire` and `marking/m4`.
  - Change the paper references to M4: the front matter `id: m4`, the titles, the paths and the mark commands.
  - Leave the `_m<N>` mark suffixes unchanged.
- **FR-2.** `Mark.java` and `mark.cmd` list `m4`. M4 uses the default Section B allocation. Maven gets `-DargLine=-Dnet.bytebuddy.experimental=true` (from PR #6).
- **FR-3.** `selfcheck.sh` compiles M4. It's left out of the solution-scores loop until a model answer exists.
- **FR-4.** The README gets an M4 row. The paper says there's no model answer yet. Build `PAPER.pdf` and `papers/m4.md`.
- **FR-5.** Nothing else from PR #6 lands: no drill or paper answers, no lesson reformatting, no `HANDOFF.md` edits.

## Acceptance criteria
- **AC-1:** the M4 starter compiles on JDK 17. Its marks add up to 18/22/20/20/20 (Mark.java doesn't exit 2), and the untouched starter scores ≤ 20.
- **AC-2:** the PDF check passes, and `papers/m4.md` exists.
- **AC-3:** `scripts/selfcheck.sh` passes (it's OK if `solutions` is behind on this branch, since this branch isn't merged).
- **AC-4:** the diff against `main` touches only the FR-1–FR-4 paths.

## Approach
Copy and rename only. There are no code changes to the friend's starter or tests apart from the M2 → M4 renames.

File map:
- `mock-papers/M4-toolhire/**`, `marking/m4/**` and `papers/m4.md` (new)
- `marking/Mark.java`, `marking/mark.cmd`, `scripts/selfcheck.sh` and `README.md` (edited)
- `.specclaw/changes/006-m4-toolhire-from-pr6/**`
