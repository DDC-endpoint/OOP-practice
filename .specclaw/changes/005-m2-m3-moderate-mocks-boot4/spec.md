# Spec: M2 + M3 moderate mocks on the real exam stack

**Change:** 005-m2-m3-moderate-mocks-boot4 · **Size:** bounded · **Date:** 2026-12-04

## Context
The LBP was postponed to 5 Dec 2026. The student sits M2 and then M3 that morning. Both papers clone the shape of the module's MODERATE mock (`D:\year-2-prep\OOP\05_LBP_Practice_Papers\OOP_LBP_Module_Mock_Moderate_Emergency_Dispatch_Paper.docx`): an abstract parent with two subclasses, integer maths, a greedy plan with selected/skipped, validation, 400/404 mapping and three or four REST operations. They follow M1's presentation (`mock-papers/M1-courier/PAPER.md`: 120 min = 110 + 10, Q1 Section A Tasks 1–3, Q2 Section B Task 4, Section C functional checks). Both are slightly harder than the module mock.

## Functional requirements

### FR-1 M2 · Festival Stage Power Planner
Location `mock-papers/M2-festival-power/`, package `edu.practice.festival`, app class `FestivalApplication`.

- **Parent class.** The abstract `Act` (supplied, complete) has:
  - `long id`, `int durationMin` and `int crew`, with getters and a protected constructor
  - the abstract methods `int powerUnits()` and `int priority()`
  - `String getType()`, which returns `getClass().getSimpleName()`
- **`BandAct` (supplied, Task 1 TODOs).** Its extra fields `int ampBlocks` and `boolean headliner` and its constructor are complete.
  - **1.1 `powerUnits` (12 marks):** `3 × ceil(durationMin / 15) + 6 × ampBlocks + crew`. Use integer ceiling, with no floating point. Use long intermediates and `Math.toIntExact`.
  - **1.2 `priority` (6 marks):**
    - a headliner is 4
    - otherwise, a set where durationMin ≥ 60 is 3
    - everything else is 1
- **`DjSet` (the student creates it, Task 2.1/2.2).** It has `int decks` and `boolean encore`, a `super(...)` chain and getters.
  - Power: `2 × ceil(durationMin / 10) + 5 × decks + crew`, computed safely.
  - Priority: 5 if encore, otherwise 2.
- **2.3 `PlanService.plan(budget, maxSlots, minPriority)` → `StagePlan`.**
  - **Filter:** keep acts whose `priority() >= minPriority`. Acts that are filtered out appear in neither list.
  - **Sort:** priority descending, then power ascending, then id ascending.
  - **Traverse the whole list:** select an act if it fits the remaining budget **and** fewer than `maxSlots` are selected. Otherwise add its id to `skipped`.
  - No concrete type checks.
  - **`StagePlan` fields:** `budget`, `powerUsed`, `powerRemaining`, `selected` (a list of `PlanLine`: `id`, `type`, `priority`, `powerUnits`) and `skipped` (`List<Long>`).
- **Task 3.**
  - `power(id)` throws `ActNotFoundException` if the id is unknown.
  - `addDj(NewDjSet)` validates each field and throws `IllegalArgumentException` if a value is out of range. It also rejects a duplicate id. It computes the power before saving.

    | Field | Allowed range |
    |---|---|
    | `id` | 1–10,000 |
    | `durationMin` | 10–240 |
    | `crew` | 0–50 |
    | `decks` | 1–8 |

  - The plan parameters are validated: `budget` ≤ 0, `maxSlots` < 1, or `minPriority` outside 0–5 gives 400.
  - The handler maps the errors: `IllegalArgumentException` → 400 `BAD_REQUEST`, `ActNotFoundException` → 404 `NOT_FOUND`.
- **Task 4.**
  - `GET /acts/{id}/power` returns `{"powerUnits":n}` (5 marks).
  - `POST /acts/dj` returns 201 with the created `DjSet` (5 marks).
  - `GET /acts/plan?budget=&maxSlots=&minPriority=` uses the defaults `maxSlots=3` and `minPriority=0` (10 marks).
  - `GET /acts` is supplied.
- **Seeds.** There are 2 `BandAct` seeds plus 1 `DjSet` seed, which the student adds at the seed TODO. The author picks the values, and the paper's worked examples must show:
  - the ceiling rounding up a part block
  - one act skipped on budget **and** one skipped on the slot cap
  - an act filtered out by `minPriority`
  - the POST example + replan

### FR-2 M3 · Ferry Deck Loader
Location `mock-papers/M3-ferry-deck/`, package `edu.practice.ferry`, app class `FerryApplication`.

- **Parent class.** The abstract `Vehicle` (supplied, complete) has:
  - `long id`, `int lengthCm` and `int weightKg`, with getters
  - the abstract methods `int deckCm()` and `int priority()`
  - the **concrete** method `boolean hazardous()`, which returns false. `Lorry` overrides it.
  - `getType()` as in M2
- **`Car` (supplied, Task 1 TODOs).** It has `int passengers` and `boolean blueBadge`.
  - **1.1 `deckCm` (12 marks):** `lengthCm + 60 + 10 × ceil(weightKg / 500)`, computed safely.
  - **1.2 `priority` (6 marks):**
    - a blue badge is 4
    - otherwise, 4 or more passengers is 2
    - everything else is 1
- **`Lorry` (the student creates it, Task 2.1/2.2).** It has `int axles` and `boolean hazardousLoad`.
  - `deckCm`: `lengthCm + 120 + 40 × axles`.
  - `priority`: 5 if hazardous, otherwise 3.
  - It overrides `hazardous()` to return `hazardousLoad`.
- **2.3 `LoadService.load(deckCm, maxWeightKg, excludeHazardous)` → `LoadPlan`.**
  - **Filter:** when `excludeHazardous` is true, drop vehicles where `hazardous()` is true. They appear in neither list.
  - **Sort:** priority descending, then deckCm ascending, then id ascending.
  - **Select** a vehicle only if it fits **both** the remaining deck and the remaining weight. Otherwise add it to `skipped`.
  - No type checks.
  - **`LoadPlan` fields:** `deckCm`, `deckUsed`, `deckRemaining`, `maxWeightKg`, `weightUsed`, `weightRemaining`, `selected` (a list of `LoadLine`: `id`, `type`, `priority`, `deckCm`, `weightKg`) and `skipped`.
- **Task 3.**
  - `deck(id)` and `remove(id)` throw `VehicleNotFoundException` if the id is unknown.
  - `addLorry(NewLorry)` validates each field and throws `IllegalArgumentException` if a value is out of range. It also rejects a duplicate id.

    | Field | Allowed range |
    |---|---|
    | `id` | 1–10,000 |
    | `lengthCm` | 300–2,500 |
    | `weightKg` | 1,000–44,000 |
    | `axles` | 2–6 |

  - `load` parameters: `deckCm` ≤ 0 or `maxWeightKg` ≤ 0 gives 400.
  - The handler maps the errors: 400 `BAD_REQUEST` and 404 `NOT_FOUND`.
- **Task 4.**
  - `GET /vehicles/{id}/deck` returns `{"deckCm":n}` (4 marks).
  - `POST /vehicles/lorry` returns 201 (5 marks).
  - `GET /vehicles/load?deckCm=&maxWeightKg=&excludeHazardous=` defaults to `false` (7 marks).
  - `DELETE /vehicles/{id}` returns 204, or 404 if the id is unknown (4 marks).
  - `GET /vehicles` is supplied.
- **Seeds.** There are 2 `Car` seeds plus 1 `Lorry` seed, which the student adds. The worked examples must show:
  - a vehicle skipped on **weight** while deck space remains
  - one vehicle skipped on deck space
  - the hazardous exclusion
  - a part 500 kg block rounding up
  - DELETE followed by a replan

### FR-3 Shared paper conventions (both papers)
- They follow `.specclaw/context.md` → "New or reworked papers follow the module mock's conventions":
  - no records, no dto
  - request classes have a no-arg constructor + setters
  - `GlobalExceptionHandler` + `ErrorResponse(code, message)` with TODOs
  - port 8080
  - exactly one new class
  - unfinished bodies throw `UnsupportedOperationException("m2: …")`
  - TODOs are written `// TODO m2-1.1: …`
- **Stack:**
  - parent `spring-boot-starter-parent` **4.1.1**, `java.version` **25**
  - `spring-boot-starter-webmvc`, `spring-boot-starter-webmvc-test` (test)
  - `springdoc-openapi-starter-webmvc-ui` **3.x**, with the version proven to start on 4.1.1. 3.1.1 is in `~/.m2`.
  - the Maven wrapper (copy it from M1)
- **`PAPER.md`:** front matter like M1 (`id: m2`, `kind: mock`, `difficulty: 4`, `timeMinutes: 120`, the task list). Its sections mirror M1:
  - instructions
  - scenario
  - seed table
  - files supplied
  - tasks with marks
  - illustrative calculations table
  - REST operations to demonstrate
  - Section C checks table (C1–C6 = 3/3/3/3/4/4)
  - submission
  - a line on the stack: "This mock runs JDK 25 + Spring Boot 4.1.1, the same as the real exam."
- **Also:** `requests.http`, `PAPER.pdf` (via `scripts/build-pdfs.sh`) and `papers/m2.md` / `papers/m3.md` (via `scripts/sync-papers.sh`).
- The scenarios are fictional and claim nothing about the real exam.

### FR-4 Marking
- **Layout:** `marking/m2/src/test/java/marking/` and `marking/m3/...` hold `Task1Test` (18), `Task2Test` (22), `Task3Test` (20), `Task4Test` (20) and `SectionCTest` (20), with methods named `_m<N>`. Copy `Reflect`/`SourceScan`/`Stubs` patterns from `marking/m1`.
- **The Boot 4 APIs:**
  - **No `@MockBean`:** use `@MockitoBean` (`org.springframework.test.context.bean.override.mockito`).
  - **Section C:** prefer `@SpringBootTest(classes=…, webEnvironment=RANDOM_PORT)` + `@LocalServerPort` + `java.net.http.HttpClient`, with the Jackson that 4.1.1 ships (Jackson 3, `tools.jackson.databind`) to parse the response. This avoids `TestRestTemplate` moving modules.
  - **MockMvc:** use the Boot 4 packages if needed.
- **Every rule** is tested with at least 2 inputs, including one that's not in the paper.
- **`Mark.java`:**
  - `m1|m2|m3` use the `SectionCTest` allocation.
  - For `m2`/`m3`, the Maven child process gets `JAVA_HOME` = a JDK 25. It looks in this order:
    1. the env `JAVA25_HOME`
    2. the first `C:\Program Files\Eclipse Adoptium\jdk-25*`
    3. `C:\Program Files\Java\jdk-25*`
    4. otherwise the inherited `JAVA_HOME`, with a warning
  - Mark.java itself still runs on JDK 17+.
  - The usage text lists m2 and m3.
- **`scripts/selfcheck.sh`:** add m2 and m3 to `PAPERS`, and use the JDK 25 `JAVA_HOME` for their Maven runs.

### FR-5 Solutions + docs
- The model answers sit on the `solutions` branch, and differ only under `src/main/`.
- `README.md`: an "M2 / M3 (real exam stack: JDK 25 + Boot 4.1.1)" section covering the order (M2 then M3), how to open in IntelliJ with JDK 25 as the project SDK, and the mark commands.
- `.specclaw/context.md`: update the stack line.

## Acceptance criteria
- **AC-1:** both starters compile under JDK 25 (`./mvnw test-compile`), and the app starts with Swagger at `/swagger-ui.html` (smoke-checked once per paper).
- **AC-2:** the marks declared in each paper sum to 18/22/20/20/20 (Mark.java exits 0, not 2).
- **AC-3:** an untouched starter scores ≤ 20/100, and the solution scores exactly 100/100, for both m2 and m3, via `marking/mark.sh`.
- **AC-4:** every number in each `PAPER.md` illustrative-calculations table and Section C table matches the solution's actual output. Section C tests assert those exact values.
- **AC-5:** `PAPER.pdf` is built and the `check.mjs` pass is green. `papers/m2.md` and `papers/m3.md` exist.
- **AC-6:** `solutions` contains the branch, and its diff against the branch is limited to `src/main/`. `scripts/selfcheck.sh` passes on the branch (m1, p1–p3 unchanged).
- **AC-7:** no concrete-type check in either solution's plan/load service (SourceScan test). Each paper creates exactly one new class.

## Edge cases
- Ceiling at exact multiples: 15 → 1 block, 16 → 2 blocks.
- `maxSlots` reached while later acts would still fit the budget: they go to `skipped`.
- Weight fits but deck doesn't, and the reverse.
- DELETE of an unknown id → 404. DELETE then GET deck → 404.
- `minPriority=5` → only encore sets are considered.

## Approach
One decision: the papers clone M1's project/marking pattern exactly, and only the stack (Boot 4.1.1/JDK 25) and the scenario change. Mark.java picks the JDK per paper.

File map:
- `mock-papers/M2-festival-power/**` and `mock-papers/M3-ferry-deck/**` (new)
- `marking/m2/**` and `marking/m3/**` (new)
- `marking/Mark.java` and `scripts/selfcheck.sh` (edited)
- `papers/m2.md` and `papers/m3.md` (new)
- `README.md` and `.specclaw/context.md` (edited)
- `solutions` branch: `mock-papers/M2-*/src/main/**` and `mock-papers/M3-*/src/main/**`
