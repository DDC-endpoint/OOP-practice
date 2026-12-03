---
id: m3
module: OOP
kind: mock
title: "M3 · Mock · Ferry Deck Loader API"
difficulty: 4
timeMinutes: 120
tasks:
  - { name: "Task 1 – Complete Car", marks: 18 }
  - { name: "Task 2 – Create Lorry and plan the deck load", marks: 22 }
  - { name: "Task 3 – Lookup, removal, validation and HTTP errors", marks: 20 }
  - { name: "Task 4 – Expose four REST operations", marks: 20 }
  - { name: "Section C – Six functional checks", marks: 20 }
---

# 5COSC019W | OBJECT ORIENTED PROGRAMMING

## MOCK PRACTICE EXAM M3

**120-minute mock practical (110 minutes to code and test + 10 minutes to ZIP and upload) | Ferry Deck Loader API**

**STUDENT PRACTICE PAPER • Entirely fictional. Written for this practice pack; NOT part of the live assessment and NOT a prediction of it.**

## Exam instructions

This mock follows the official LBP exam-day instructions and the conventions of the module team's own mock paper.

- **Time:** 120 minutes. Spend the first **110** reading, coding and testing. Keep the **final 10 minutes only** for zipping the project (in the real exam, also uploading it to Blackboard). Set the timer once and don't pause it.
- **Order:** do the questions in order. **Question 1 – Section A** (Java and OOP: Tasks 1–3), then **Question 2 – Section B** (Spring Boot and REST: Task 4), then **Section C – Functional verification** (run the app and check it in Swagger UI). Maximum 100 marks. Challenge level: Moderate, a little harder than the module's moderate mock.
- **Exactly ONE new Java class:** `Lorry` (Task 2). Everything else goes under the existing `// TODO m3-…` comments. Don't create other classes, and don't modify the supplied parent class, repository API, request or response classes unless a task tells you to.
- **Conventions (as in the module's mock):**
  - the packages are `controller`, `exception`, `model`, `repository` and `service`, and there is **no** `dto` package
  - request and response types are **ordinary Java classes with getters, not records**
  - errors go through `GlobalExceptionHandler` and `ErrorResponse`
  - URLs have no `/api` prefix
  - the app runs on `http://localhost:8080`
- **Testing tool:** the starter includes **Swagger UI** at `http://localhost:8080/swagger-ui.html`. Use it to run every request. Don't add any dependency.
- **Stack:** this mock runs JDK 25 + Spring Boot 4.1.1, the same as the real exam. In IntelliJ, set the project SDK to a JDK 25 (File → Project Structure → Project).
- **Sit it like the real thing:** no notes, no lessons, no AI, no solutions, no earlier code of your own while the timer runs. Only this project open in IntelliJ.
- Save often. Keep the project compiling: a project that doesn't compile can't pass Section C. Attempt every task, even if some parts don't work.

## Scenario

A small island ferry loads vehicles onto one car deck before each sailing. Every vehicle needs a length of deck lane, measured in **centimetres**, and adds its weight in **kilograms** to the ship's load. A **Car** needs its own length plus a gap and extra lane for every started 500 kg block. A **Lorry** needs its own length plus a cab gap and extra lane for every axle, and it may carry a hazardous load. Each vehicle also has a boarding priority. A deterministic greedy routine decides which vehicles board, within **both** the deck length and the weight limit, and can leave hazardous loads ashore. All values are integers. No external database is needed.

## Seed data

| Vehicle | Constructor values | Starter-project status |
|---|---|---|
| Car 1 | `new Car(1, 450, 1320, 5, false)` (450 cm, 1,320 kg, 5 passengers, no blue badge) | Already seeded |
| Car 2 | `new Car(2, 520, 2150, 2, true)` (520 cm, 2,150 kg, 2 passengers, blue badge) | Already seeded |
| Lorry 3 | `new Lorry(3, 1650, 18000, 3, true)` (1,650 cm, 18,000 kg, 3 axles, hazardous load) | Add this seed only |

Once you finish Task 2, add `new Lorry(3, 1650, 18000, 3, true)` at the TODO in `VehicleRepository`. Don't add duplicate cars.

## Files supplied

The starter (package `edu.practice.ferry`) contains:

| Package | Files |
|---|---|
| (root) | `FerryApplication` (port 8080, Swagger UI at `/swagger-ui.html`) |
| `model` | `Vehicle` (abstract parent, complete: `id`, `lengthCm`, `weightKg` and their getters; abstract `deckCm()` and `priority()`; a **concrete** `hazardous()` that returns `false`; `getType()` returning the class name), `Car` (fields `passengers` and `blueBadge`, constructor and getters complete; two TODO methods), and the plain request/response classes `NewLorry` (`id`, `lengthCm`, `weightKg`, `axles`, `hazardousLoad`, with a no-arg constructor and setters), `DeckResponse` (`deckCm`), `LoadLine` (`id`, `type`, `priority`, `deckCm`, `weightKg`) and `LoadPlan` (`deckCm`, `deckUsed`, `deckRemaining`, `maxWeightKg`, `weightUsed`, `weightRemaining`, `selected`, `skipped`) |
| `repository` | `VehicleRepository`, an in-memory `ConcurrentHashMap` with `all`, `find`, `exists`, `save`, `delete` and a seed TODO |
| `service` | `LoadService` with TODO methods `deck`, `addLorry`, `remove`, `load` |
| `controller` | `VehicleController` with `GET /vehicles` and TODOs for the rest |
| `exception` | `ErrorResponse` (`code`, `message`), `VehicleNotFoundException`, `GlobalExceptionHandler` (TODO) |

Implement the stated TODOs. Create the one new class, `Lorry`, yourself. Use the repository seed comment to add Lorry 3 after creating it.

## Assessment and marking

| Question / section | Component | Marks | Assessed outcome |
|---|---|---|---|
| Question 1 – Section A | Task 1 – Complete the first subclass | 18 | LO1 – OOP principles |
| Question 1 – Section A | Task 2 – New subclass + deck planning | 22 | LO1 – OOP principles |
| Question 1 – Section A | Task 3 – Service logic, validation and errors | 20 | LO2 – API implementation |
| Question 2 – Section B | Task 4 – Controller/API integration | 20 | LO2 – API implementation |
| Section C | Functional verification (six checks) | 20 | LO3 – Running implementation |
| | **Total** | **100** | |

## Question 1 – Section A: Java and Object-Oriented Programming

Tasks 1–3: subclasses, constructor chaining, overriding abstract **and** concrete methods, safe integer arithmetic, validation, service-layer logic and collection operations.

## Task 1 – Complete Car [18 marks, LO1]

**1.1 Implement `deckCm()` – 12 marks**

- Complete the `// TODO m3-1.1` in `Car`.
- `deckCm` = `lengthCm` + 60 + 10 × the number of **started** 500 kg blocks of `weightKg`. 1–500 kg is one block, 501–1,000 kg is two, and exactly 1,000 kg is still two.
- Use integer ceiling division, with no floating point. Use `long` for the intermediate arithmetic and convert with `Math.toIntExact`, so a result that doesn't fit in an `int` throws `ArithmeticException` instead of silently wrapping. The rounding must stay correct for any positive `int` weight, including weights close to `Integer.MAX_VALUE`.
- The supplied fields, constructor and getters are already complete and aren't part of this TODO.

**1.2 Implement `priority()` – 6 marks**

- Complete the `// TODO m3-1.2` in `Car`.
- A car with a blue badge has priority **4**.
- Otherwise, a car carrying **4 or more** passengers has priority **2**.
- Every other car has priority **1**.

## Task 2 – Create Lorry and plan the deck load [22 marks, LO1]

**2.1 Create the `Lorry` class – 7 marks**

- Create `Lorry` in `edu.practice.ferry.model`, extending `Vehicle`.
- Give it a public constructor `(long id, int lengthCm, int weightKg, int axles, boolean hazardousLoad)`. Initialise the inherited values by chaining to the parent constructor with `super(...)`.
- Add the fields `private final int axles` and `private final boolean hazardousLoad`, with getters `getAxles()` and `isHazardousLoad()`.

**2.2 Implement the Lorry calculations – 7 marks**

- Override both abstract methods of `Vehicle`:
  - `deckCm` = `lengthCm` + 120 + 40 × `axles`, computed safely as in Task 1 (`long` + `Math.toIntExact`)
  - `priority` = **5** when `hazardousLoad` is true, otherwise **3**
- Also override the **concrete** method `hazardous()` that `Lorry` inherits from `Vehicle`, so that it returns `hazardousLoad`. A `Car` keeps the parent's version, which returns `false`.

**2.3 Implement `LoadService.load(deckCm, maxWeightKg, excludeHazardous)` – 8 marks**

- **Filter:** when `excludeHazardous` is true, leave out every vehicle whose `hazardous()` is true. Vehicles left out this way appear in **neither** `selected` nor `skipped`.
- **Sort** the remaining vehicles by priority descending, then `deckCm()` ascending, then ID ascending.
- **Traverse the whole sorted list.** Select a vehicle only if its `deckCm()` fits the remaining deck **and** its `weightKg` fits the remaining weight. Otherwise add its ID to `skipped` and keep going, because a later, smaller or lighter vehicle may still fit. `skipped` lists IDs in the order they were considered. An exact fit is allowed.
- Return a `new LoadPlan(deckCm, deckUsed, deckRemaining, maxWeightKg, weightUsed, weightRemaining, selected, skipped)`. Each selected vehicle becomes a `new LoadLine(id, type, priority, deckCm, weightKg)`, where `type` comes from `getType()`.

**Do not use `instanceof`, `getClass()` or any other concrete subclass check in `LoadService`.** Call `deckCm()`, `priority()` and `hazardous()` through `Vehicle` references so the algorithm works for both vehicle types. Add the Lorry 3 seed to `VehicleRepository` once your class exists.

## Task 3 – Lookup, removal, validation and HTTP errors [20 marks, LO2]

**3.1 Look up and remove a vehicle – 6 marks**

- `deck(id)` returns the `deckCm()` of the vehicle with that ID.
- `remove(id)` deletes the vehicle with that ID from the repository.
- For an ID that doesn't exist, both throw `VehicleNotFoundException`.

**3.2 Validate and add a lorry – 7 marks**

- Implement `addLorry(NewLorry)` with the supplied request class. Validate each field (all ranges inclusive):

  | Field | Allowed range |
  |---|---|
  | `id` | 1–10,000 |
  | `lengthCm` | 300–2,500 |
  | `weightKg` | 1,000–44,000 |
  | `axles` | 2–6 |

- Reject a duplicate vehicle ID.
- An invalid value or a duplicate ID raises `IllegalArgumentException` for `GlobalExceptionHandler` to handle, and nothing is saved. A valid lorry is saved and returned.

**3.3 Validate the load parameters and handle exceptions – 7 marks**

- `load` rejects `deckCm` ≤ 0 or `maxWeightKg` ≤ 0 with `IllegalArgumentException`.
- `GlobalExceptionHandler` maps:
  - `IllegalArgumentException` → HTTP 400 with `new ErrorResponse("BAD_REQUEST", message)`
  - `VehicleNotFoundException` → HTTP 404 with `new ErrorResponse("NOT_FOUND", message)`
- Each error response carries a descriptive message. Never return HTTP 200 for an error.

## Question 2 – Section B: Spring Boot and REST API

Task 4: the controller, using the existing project structure. Keep the handlers thin and delegate all logic to `LoadService`.

## Task 4 – Expose four REST operations [20 marks, LO2]

- **4.1 – 4 marks:** `GET /vehicles/{id}/deck` returns a JSON object containing `deckCm`, for example `{"deckCm":540}` for Car 1. Use the supplied `DeckResponse`.
- **4.2 – 5 marks:** `POST /vehicles/lorry` accepts a `NewLorry` JSON body and returns **HTTP 201 Created** with the created `Lorry` in the body.
- **4.3 – 7 marks:** `GET /vehicles/load?deckCm=3000&maxWeightKg=20000&excludeHazardous=false` returns the `LoadPlan`. `deckCm` and `maxWeightKg` are required query parameters. `excludeHazardous` **defaults to `false`** when it is omitted.
- **4.4 – 4 marks:** `DELETE /vehicles/{id}` removes the vehicle and returns **HTTP 204 No Content**. An unknown ID returns HTTP 404 (through your handler).

`GET /vehicles` is already implemented in the supplied controller. Keep it: it lists the vehicles and isn't one of the four TODO operations.

## Illustrative calculations and expected behaviour

| Check | Calculation / expected result |
|---|---|
| Car 1 | 1,320 kg = 3 started 500 kg blocks (2.64 rounds up), so 450 + 60 + 10 × 3 = **540 cm**. 5 passengers, no badge: priority **2**. |
| Car 2 | 2,150 kg = 5 started blocks, so 520 + 60 + 10 × 5 = **630 cm**. Blue badge: priority **4**. At exactly 2,000 kg it would be 4 blocks (620 cm). |
| Lorry 3 | 1,650 + 120 + 40 × 3 = **1,890 cm**. Hazardous load: priority **5**, and `hazardous()` is true. |
| `deckCm=3000`, `maxWeightKg=20000` | Sorted order [3, 2, 1]. Select 3 (1,110 cm and 2,000 kg left). **Skip 2 on weight**: 630 cm still fits the deck, but 2,150 kg doesn't fit the 2,000 kg left. Select 1 (540 cm, 1,320 kg). Selected [3, 1], skipped [2]. deckUsed 2,430, deckRemaining 570, weightUsed 19,320, weightRemaining 680. |
| `deckCm=1100`, `maxWeightKg=20000`, `excludeHazardous=true` | Lorry 3 is left out and appears in neither list. Select 2 (470 cm left). **Skip 1 on deck**: 540 cm doesn't fit the 470 cm left, although its weight would. Selected [2], skipped [1]. deckUsed 630, deckRemaining 470, weightUsed 2,150, weightRemaining 17,850. |
| Same, without `excludeHazardous` | The default is `false`, so Lorry 3 is considered: skipped on deck (1,890 > 1,100). Selected [2], skipped [3, 1]. |
| POST lorry 4 | `{"id":4,"lengthCm":1200,"weightKg":9500,"axles":2,"hazardousLoad":false}` → 201. 1,200 + 120 + 40 × 2 = **1,400 cm**, priority **3**. At 3000 / 20000 the plan becomes selected [3, 1], skipped [2, 4]. |
| DELETE lorry 3, then replan | `DELETE /vehicles/3` → 204, then `GET /vehicles/3/deck` → 404. At 3000 / 20000: sorted [2, 4, 1], all fit. Selected [2, 4, 1], skipped []. deckUsed 2,570, deckRemaining 430, weightUsed 12,970, weightRemaining 7,030. |

Expected shape of `GET /vehicles/load?deckCm=3000&maxWeightKg=20000` on the seed data:

```json
{"deckCm":3000,"deckUsed":2430,"deckRemaining":570,"maxWeightKg":20000,"weightUsed":19320,"weightRemaining":680,
 "selected":[{"id":3,"type":"Lorry","priority":5,"deckCm":1890,"weightKg":18000},
             {"id":1,"type":"Car","priority":2,"deckCm":540,"weightKg":1320}],
 "skipped":[2]}
```

## REST operations to demonstrate

```
GET    /vehicles
GET    /vehicles/1/deck
GET    /vehicles/3/deck
GET    /vehicles/load?deckCm=3000&maxWeightKg=20000
GET    /vehicles/load?deckCm=1100&maxWeightKg=20000&excludeHazardous=true
POST   /vehicles/lorry   JSON {"id":4,"lengthCm":1200,"weightKg":9500,"axles":2,"hazardousLoad":false}
DELETE /vehicles/3
```

Run them in **Swagger UI**: start `FerryApplication`, then open `http://localhost:8080/swagger-ui.html` (it redirects to `/swagger-ui/index.html`). The OpenAPI document is at `http://localhost:8080/v3/api-docs`.

1. Expand an operation and click **Try it out**.
2. Fill in the path or query values, or paste the JSON into **Request body**.
3. Click **Execute**.
4. Read **Server response → Code**, then the **Response body**. The **Responses** table under it only lists the codes Swagger expects, not what your app answered.

`requests.http` in this folder has the same requests and the error cases (IntelliJ Ultimate HTTP Client). curl also works: `curl -i "http://localhost:8080/vehicles/load?deckCm=3000&maxWeightKg=20000"`. POST and DELETE change the in-memory data, so restart the app to get back to the seed state.

## Section C – Functional verification: six checks [20 marks, LO3]

Run the application and verify the endpoints in Swagger UI. Each functional check is scored when the running application shows the required output or behaviour. The checks are independent of the Section A and B source-code credit. Start each check from a fresh start of the app (seed data only).

| Ref. | Functional check | Marks |
|---|---|---|
| C1 | Car 1 needs 540 cm of deck (1,320 kg rounds up to 3 blocks) and Car 2 needs 630 cm. | 3 |
| C2 | Lorry 3 needs 1,890 cm and appears in a plan as type `Lorry` with priority 5. | 3 |
| C3 | At `deckCm=3000&maxWeightKg=20000` the plan selects [3, 1] and skips [2] on weight; deckUsed 2,430, deckRemaining 570, weightUsed 19,320, weightRemaining 680. | 3 |
| C4 | At `deckCm=1100&maxWeightKg=20000&excludeHazardous=true` the plan selects [2], skips [1], and Lorry 3 is in neither list. Without `excludeHazardous` the plan equals `excludeHazardous=false` and skips [3, 1]. | 3 |
| C5 | An unknown ID (`GET …/deck` or `DELETE`) returns 404 `NOT_FOUND`. `deckCm` or `maxWeightKg` ≤ 0, an out-of-range POST field or a duplicate ID returns 400 `BAD_REQUEST`. Nothing invalid is stored. | 4 |
| C6 | POST lorry 4 returns 201, it needs 1,400 cm, `GET /vehicles` lists it and the 3000 / 20000 plan skips [2, 4]. `DELETE /vehicles/3` returns 204, a second DELETE returns 404, and the replan selects [2, 4, 1] using 2,570 cm and 12,970 kg. | 4 |
| | **Total** | **20** |

## Submission and final checks

- Until minute 110: start the application and run both normal and invalid cases in Swagger UI (every check in Section C, plus one invalid case per operation).
- **At minute 110, stop coding.** Stop the app. Zip the complete Maven project folder (including `pom.xml`, sources, resources and any test files). Do not submit only `.java` files.
- Open the ZIP and confirm that it contains `pom.xml`, `src/main/java/...` and your new `Lorry` class. In the real exam, upload it to **Blackboard** before minute 120, and raise your hand if the upload fails.

## How to sit and mark this mock

1. Set a **120-minute timer**: 110 minutes to code and test, then practise the ZIP in the last 10. Work only in `mock-papers/M3-ferry-deck`, with only this folder open in IntelliJ and a **JDK 25** as the project SDK. Use no hints, lessons or solutions until the timer ends.
2. When time is up, stop typing and mark it from the repo root:

   ```
   java marking/Mark.java m3 mock-papers/M3-ferry-deck
   ```

   On Windows: `marking\mark.cmd m3 mock-papers\M3-ferry-deck`. The runner itself works on JDK 17 or newer, and it runs this paper's Maven build with a JDK 25 (set `JAVA25_HOME` to your JDK 25 folder if it can't find one).
3. The runner copies the marking tests into `src/test/java/marking`, runs them, and prints a mark per line, per task and out of 100. Read every `[ ]` line, then fix and re-mark if you want to practise the gaps.
4. Compare with the model solution: `git diff main solutions -- mock-papers/M3-ferry-deck`.
5. Practise the viva: explain out loud why `deckCm()` is abstract in `Vehicle` but `hazardous()` is not, what `@Override` on `hazardous()` changes for a `Lorry` held in a `Vehicle` variable, how your comparator chains its three keys, why `Math.toIntExact` is safer than an `(int)` cast, and why `DELETE` answers 204 with no body.

**This is a fictional practice paper written for this pack. It is not the real exam and does not predict its content. The score is an estimate from the rules stated above. Staff marking and the viva can differ.**
