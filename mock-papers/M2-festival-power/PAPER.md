---
id: m2
module: OOP
kind: mock
title: "M2 · Mock · Festival Stage Power Planner API"
difficulty: 4
timeMinutes: 120
tasks:
  - { name: "Task 1 – Complete BandAct", marks: 18 }
  - { name: "Task 2 – Create DjSet and plan the stage", marks: 22 }
  - { name: "Task 3 – Validation, lookup and error handling", marks: 20 }
  - { name: "Task 4 – Expose three REST operations", marks: 20 }
  - { name: "Section C – Six functional checks", marks: 20 }
---

# 5COSC019W | OBJECT ORIENTED PROGRAMMING

## MOCK PRACTICE EXAM M2

**120-minute mock practical (110 minutes to code and test + 10 minutes to ZIP and upload) | Festival Stage Power Planner API**

**STUDENT PRACTICE PAPER • Entirely fictional. Written for this practice pack; NOT part of the live assessment and NOT a prediction of it.**

## Exam instructions

This mock follows the official LBP exam-day instructions and the conventions of the module team's own moderate mock paper. It is slightly harder than that mock: the plan has a slot cap and a priority filter as well as a budget.

- **Time:** 120 minutes. Spend the first **110** reading, coding and testing. Keep the **final 10 minutes only** for zipping the project (in the real exam, also uploading it to Blackboard). Set the timer once and don't pause it.
- **Order:** do the questions in order. **Question 1 – Section A** (Java and OOP: Tasks 1–3), then **Question 2 – Section B** (Spring Boot and REST: Task 4), then **Section C – Functional verification** (run the app and check it in Swagger UI). Maximum 100 marks. Challenge level: Moderate.
- **Exactly ONE new Java class:** `DjSet` (Task 2). Everything else goes under the existing `// TODO` comments. Don't create other classes, and don't modify the supplied parent class, configuration, repository API, request or response classes unless a task tells you to.
- **Conventions (as in the module's mock):**
  - the packages are `controller`, `exception`, `model`, `repository` and `service`, and there is **no** `dto` package
  - request and response types are **ordinary Java classes with getters, not records**
  - errors go through `GlobalExceptionHandler` and `ErrorResponse`
  - URLs have no `/api` prefix
  - the app runs on `http://localhost:8080`
- **Testing tool:** the starter includes **Swagger UI** at `http://localhost:8080/swagger-ui.html`. Use it to run every request. Don't add any dependency.
- **Stack:** this mock runs JDK 25 + Spring Boot 4.1.1, the same as the real exam. In IntelliJ, set the project SDK to JDK 25.
- **Sit it like the real thing:** no notes, no lessons, no AI, no solutions, no earlier code of your own while the timer runs. Only this project open in IntelliJ.
- Save often. Keep the project compiling: a project that doesn't compile can't pass Section C. Attempt every task, even if some parts don't work.

## Scenario

A one-day music festival plans what plays on its second stage. Every act draws **power units** from the stage's generator, and each kind of act has its own power formula and booking priority. A **BandAct** draws power for every started 15-minute block, for each amplifier block and for each crew member. A **DjSet** draws power for every started 10-minute block, for each deck and for each crew member. The generator has a limited power budget and the stage has a limited number of slots, so a deterministic greedy routine decides which acts are booked. All values are integers. No external database is needed.

## Seed data

| Act | Constructor values | Starter-project status |
|---|---|---|
| BandAct 1 | `BandAct(1, 50, 4, 2, false)`: 50 min, crew 4, 2 amp blocks, not a headliner | Already seeded |
| BandAct 2 | `BandAct(2, 90, 6, 4, true)`: 90 min, crew 6, 4 amp blocks, headliner | Already seeded |
| DjSet 3 | `DjSet(3, 45, 2, 2, true)`: 45 min, crew 2, 2 decks, encore | Add this seed only |

Add `new DjSet(3, 45, 2, 2, true)` at the seed TODO in `ActRepository` after creating the `DjSet` class. Do not add duplicate `BandAct` objects.

## Files supplied

The starter (package `edu.practice.festival`) contains:

| Package | Files |
|---|---|
| (root) | `FestivalApplication` (port 8080, Swagger UI at `/swagger-ui.html`) |
| `model` | `Act` (abstract parent, complete: `id`, `durationMin`, `crew` with getters, a protected constructor, abstract `powerUnits()` and `priority()`, and `getType()`, which returns the class's simple name), `BandAct` (fields, constructor and getters complete; `powerUnits()` and `priority()` are TODO), and the plain request/response classes `NewDjSet` (`id`, `durationMin`, `crew`, `decks`, `encore`, with a no-arg constructor and setters), `PowerReading` (`powerUnits`), `PlanLine` (`id`, `type`, `priority`, `powerUnits`) and `StagePlan` (`budget`, `powerUsed`, `powerRemaining`, `selected`, `skipped`), each with a constructor and getters |
| `repository` | `ActRepository`, an in-memory `ConcurrentHashMap` holding the two `BandAct` seeds, with a seed TODO |
| `service` | `PlanService` with TODO methods `power`, `addDj` and `plan` |
| `controller` | `ActController` with `GET /acts` and a TODO for the rest |
| `exception` | `ErrorResponse` (`code`, `message`), `ActNotFoundException`, `GlobalExceptionHandler` (TODO) |

Implement the stated TODOs. Create the one new class, `DjSet`, yourself. Use the repository seed comment to add the sample object after creating it.

## Assessment and marking

| Question / section | Component | Marks | Assessed outcome |
|---|---|---|---|
| Question 1 – Section A | Task 1 – First subclass methods | 18 | LO1 – OOP principles |
| Question 1 – Section A | Task 2 – New subclass + stage planning | 22 | LO1 – OOP principles |
| Question 1 – Section A | Task 3 – Validation, lookup and errors | 20 | LO2 – API implementation |
| Question 2 – Section B | Task 4 – Controller/API integration | 20 | LO2 – API implementation |
| Section C | Functional verification (six checks) | 20 | LO3 – Running implementation |
| | **Total** | **100** | |

## Question 1 – Section A: Java and Object-Oriented Programming

Tasks 1–3: method overriding, a new subclass with constructor chaining, safe integer arithmetic, validation, service-layer logic and collection operations.

## Task 1 – Complete BandAct methods [18 marks, LO1]

### 1.1 Implement `powerUnits()` [12 marks]

Complete the `powerUnits()` TODO in the supplied `BandAct` class.

- Formula: `powerUnits = 3 × ceil(durationMin / 15) + 6 × ampBlocks + crew`.
- `ceil(durationMin / 15)` is the number of **started** 15-minute blocks: 1–15 minutes is one block, and 16–30 minutes is two. Use **integer** arithmetic for the ceiling, with no floating point. It must stay correct for any positive `int` duration, including values close to `Integer.MAX_VALUE`.
- Use `long` for the intermediate arithmetic and convert to the `int` result with `Math.toIntExact`, so a result that doesn't fit in an `int` throws `ArithmeticException` instead of silently overflowing.
- The supplied inheritance, constructor and getters are already complete and are not part of this TODO.

### 1.2 Implement `priority()` [6 marks]

Complete the `priority()` TODO in `BandAct`, correctly overriding the abstract parent method.

- A headliner has priority **4**.
- Otherwise, a set where `durationMin ≥ 60` has priority **3**.
- Every other band act has priority **1**.

## Task 2 – Create DjSet and plan the stage [22 marks, LO1]

### 2.1 Create the `DjSet` class [7 marks]

- Create `DjSet` in the `model` package, extending `Act`.
- Give it a public constructor `(long id, int durationMin, int crew, int decks, boolean encore)`.
- Initialise the inherited `id`, `durationMin` and `crew` by chaining to the parent constructor with `super(...)`. Store `decks` and `encore` in `private final` fields of the subclass.
- Expose them through the getters `getDecks()` and `isEncore()`.

### 2.2 Implement the DjSet calculations [7 marks]

Override both abstract methods inherited from `Act`.

- Formula: `powerUnits = 2 × ceil(durationMin / 10) + 5 × decks + crew`, where `ceil(durationMin / 10)` counts **started** 10-minute blocks.
- Use the same safe arithmetic as Task 1: an integer ceiling, `long` intermediates and `Math.toIntExact`.
- Priority is **5** when `encore` is true, otherwise **2**.

### 2.3 Implement `PlanService.plan(budget, maxSlots, minPriority)` [8 marks]

Implement the planning algorithm and return a `StagePlan`.

- **Filter:** keep only acts whose `priority() >= minPriority`. Acts that are filtered out appear in **neither** `selected` nor `skipped`.
- **Sort** the remaining acts by priority descending, then `powerUnits` ascending, then ID ascending.
- **Traverse the complete sorted list.** Select an act if its power fits the remaining budget **and** fewer than `maxSlots` acts have been selected so far. Otherwise add its ID to `skipped` and keep checking the later acts. `skipped` lists IDs in the order they were considered.
- Each selected act becomes a `new PlanLine(id, type, priority, powerUnits)`, where `type` is `act.getType()`.
- Return `new StagePlan(budget, powerUsed, powerRemaining, selected, skipped)`.

**Do not use `instanceof`, `getClass()` or any other concrete subclass check in `PlanService`.** Use the abstract `Act` methods so that the algorithm works polymorphically for both act types. Add the `DjSet` seed to `ActRepository` once your class exists.

## Task 3 – Validation, lookup and error handling [20 marks, LO2]

### 3.1 Implement the power lookup [6 marks]

Implement `PlanService.power(id)`.

- Return the `powerUnits()` value of the act with that ID.
- If the ID doesn't exist, throw `ActNotFoundException`.

### 3.2 Validate and add a DJ set [7 marks]

Implement `PlanService.addDj(NewDjSet)` using the supplied request class. Validate each field (all ranges inclusive):

| Field | Allowed range |
|---|---|
| `id` | 1–10,000 |
| `durationMin` | 10–240 |
| `crew` | 0–50 |
| `decks` | 1–8 |

- Reject a duplicate act ID.
- Invalid values and a duplicate ID must raise `IllegalArgumentException`, for `GlobalExceptionHandler` to handle. Don't save an invalid set.
- Create the `DjSet`, calculate its power before saving, save it and return it.

### 3.3 Validate the plan parameters and handle exceptions [7 marks]

- `plan` rejects `budget ≤ 0`, `maxSlots < 1`, and a `minPriority` outside 0–5 with `IllegalArgumentException`.
- `GlobalExceptionHandler` maps:
  - `IllegalArgumentException` → HTTP 400 with `new ErrorResponse("BAD_REQUEST", message)`
  - `ActNotFoundException` → HTTP 404 with `new ErrorResponse("NOT_FOUND", message)`
- Each error response must contain a descriptive message. Don't return HTTP 200 for an error.

## Question 2 – Section B: Spring Boot and REST API

Task 4: the controller, using the existing project structure. Keep the handlers thin and delegate all business logic to `PlanService`.

## Task 4 – Expose three REST operations [20 marks, LO2]

### 4.1 `GET /acts/{id}/power` [5 marks]

Return the power of the requested act as a JSON object with one field, `powerUnits` (use the supplied `PowerReading`). Example for act 1: `{"powerUnits":28}`.

### 4.2 `POST /acts/dj` [5 marks]

Accept a `NewDjSet` JSON request body and return **HTTP 201 Created** with the created `DjSet` in the response body.

### 4.3 `GET /acts/plan` [10 marks]

Implement `GET /acts/plan?budget=60&maxSlots=3&minPriority=0` and return the `StagePlan` from the planning service.

- `budget` is required.
- `maxSlots` must **default to 3** and `minPriority` must **default to 0** when they are omitted.

**Important:** `GET /acts` is already implemented in the supplied controller. Keep it: it lists the seeded acts and is not one of the three TODO operations. The controller only handles HTTP and delegates; no power maths, sorting, validation or repository access in it.

## Illustrative calculations and input

| Check | Calculation / expected result |
|---|---|
| BandAct 1 | 50 min = 4 started 15-minute blocks (3 full blocks and a part block). 3 × 4 + 6 × 2 + 4 = **28** power units. Not a headliner and under 60 min, so priority **1**. |
| BandAct 2 | 90 min = exactly 6 blocks. 3 × 6 + 6 × 4 + 6 = **48**. Headliner, so priority **4**. (If it were not a headliner, 90 ≥ 60 would give 3.) |
| DjSet 3 | 45 min = 5 started 10-minute blocks. 2 × 5 + 5 × 2 + 2 = **22**. Encore, so priority **5**. |
| `budget=60` (defaults: maxSlots 3, minPriority 0) | Sorted order [3, 2, 1]. Select 3 (22, 38 left). Skip 2, because 48 doesn't fit in 38. Select 1 (28, 10 left). selected [3, 1], skipped [2], powerUsed **50**, powerRemaining **10**. |
| `budget=100&maxSlots=2` | Select 3 (22, 78 left) and 2 (48, 30 left). Act 1 (28) would fit in 30, but both slots are taken, so it is skipped. selected [3, 2], skipped [1], powerUsed **70**, powerRemaining **30**. |
| `budget=60&minPriority=2` | Act 1 (priority 1) is filtered out and appears in neither list. Select 3 (22, 38 left), skip 2 (48). selected [3], skipped [2], powerUsed **22**, powerRemaining **38**. |
| POST DjSet 4 | Request `{"id":4,"durationMin":30,"crew":1,"decks":1,"encore":false}`. 30 min = exactly 3 blocks, so 2 × 3 + 5 × 1 + 1 = **12** power units, priority **2**. |
| After adding DjSet 4: `budget=120` | Sorted order [3, 2, 4, 1]. Select 3, 2 and 4 (82 used, 38 left). Act 1 (28) would fit in 38, but the 3 slots are full, so it is skipped. selected [3, 2, 4], skipped [1], powerUsed **82**, powerRemaining **38**. |

Expected shape of `GET /acts/plan?budget=60`:

```json
{"budget":60,"powerUsed":50,"powerRemaining":10,
 "selected":[{"id":3,"type":"DjSet","priority":5,"powerUnits":22},
             {"id":1,"type":"BandAct","priority":1,"powerUnits":28}],
 "skipped":[2]}
```

## REST operations to demonstrate

```
GET  /acts
GET  /acts/1/power
GET  /acts/3/power
GET  /acts/plan?budget=60
GET  /acts/plan?budget=100&maxSlots=2
GET  /acts/plan?budget=60&minPriority=2
POST /acts/dj   JSON {"id":4,"durationMin":30,"crew":1,"decks":1,"encore":false}
GET  /acts/plan?budget=120
```

Run them in **Swagger UI**: start `FestivalApplication`, then open `http://localhost:8080/swagger-ui.html` (it redirects to `/swagger-ui/index.html`). The OpenAPI document is at `http://localhost:8080/v3/api-docs`.

1. Expand an operation and click **Try it out**.
2. Fill in the path or query values, or paste the JSON into **Request body**.
3. Click **Execute**.
4. Read **Server response → Code**, then the **Response body**. The **Responses** table under it only lists the codes Swagger expects, not what your app answered.

`requests.http` in this folder has the same requests and the error cases (IntelliJ Ultimate HTTP Client). curl also works: `curl -i "http://localhost:8080/acts/plan?budget=60"`. POST changes the in-memory data, so restart the app to get back to the seed state.

## Section C – Functional verification: six checks [20 marks, LO3]

Run the application and verify the endpoints in Swagger UI. Each functional check is scored when the running application shows the required output or behaviour. The checks are independent of the Section A and B source-code credit. Start each check from a fresh start of the app (seed data only), because POST changes the in-memory data.

| Ref. | Functional check | Marks |
|---|---|---|
| C1 | BandAct 1 draws **28** power units with priority 1 (and BandAct 2 draws 48 with priority 4). | 3 |
| C2 | DjSet 3 draws **22** power units with priority 5. | 3 |
| C3 | `budget=60` selects [3, 1] and skips [2], with powerUsed 50 and powerRemaining 10. | 3 |
| C4 | `budget=100&maxSlots=2` selects [3, 2] and skips [1] on the slot cap. `budget=60&minPriority=2` selects [3], skips [2] and leaves act 1 out of both lists. Omitting `maxSlots` and `minPriority` behaves like 3 and 0. | 3 |
| C5 | An unknown act ID returns 404 `NOT_FOUND`. `budget ≤ 0`, `maxSlots < 1`, a `minPriority` outside 0–5, an out-of-range POST value or a duplicate ID returns 400 `BAD_REQUEST`. Nothing invalid is stored. | 4 |
| C6 | POST of DjSet 4 returns 201, `GET /acts` includes ID 4, and it draws 12. Then `budget=120` selects [3, 2, 4] and skips [1], with powerUsed 82 and powerRemaining 38. | 4 |
| | **Total** | **20** |

## Submission and final checks

- Until minute 110: start the application and run both normal and invalid cases in Swagger UI (every check in Section C, plus one invalid case per operation).
- **At minute 110, stop coding.** Stop the app. Zip the complete Maven project folder (including `pom.xml`, sources, resources and any test files). Do not submit only `.java` files.
- Open the ZIP and confirm that it contains `pom.xml`, `src/main/java/...` and your new `DjSet` class. In the real exam, upload it to **Blackboard** before minute 120, and raise your hand if the upload fails.

## How to sit and mark this mock

1. Set a **120-minute timer**: 110 minutes to code and test, then practise the ZIP in the last 10. Work only in `mock-papers/M2-festival-power`, with only this folder open in IntelliJ and JDK 25 as the project SDK. Use no hints, lessons or solutions until the timer ends.
2. When time is up, stop typing and mark it from the repo root:

   ```
   java marking/Mark.java m2 mock-papers/M2-festival-power
   ```

   On Windows: `marking\mark.cmd m2 mock-papers\M2-festival-power`. `Mark.java` itself runs on JDK 17 or later. It runs the project's Maven build on JDK 25, which it finds through `JAVA25_HOME` or in `C:\Program Files\Eclipse Adoptium\jdk-25*` or `C:\Program Files\Java\jdk-25*`.
3. The runner copies the marking tests into `src/test/java/marking`, runs them, and prints a mark per line, per task and out of 100. Read every `[ ]` line, then fix and re-mark if you want to practise the gaps.
4. Compare with the model solution: `git diff main solutions -- mock-papers/M2-festival-power`.
5. Practise the viva: explain out loud why `powerUnits()` is abstract in `Act`, how your integer ceiling counts started blocks and why it needs `long`, how your comparator orders the acts, why a filtered-out act is not "skipped", and why the controller holds no logic.

**This is a fictional practice paper written for this pack. It is not the real exam and does not predict its content. The score is an estimate from the rules stated above. Staff marking and the viva can differ.**
