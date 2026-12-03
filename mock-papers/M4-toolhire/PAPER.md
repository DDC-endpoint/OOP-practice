---
id: m4
module: OOP
kind: mock
title: "M4 · Mock · Tool Hire Pricing & Returns API"
difficulty: 3
timeMinutes: 100
tasks:
  - { name: "Task 1 – Complete HandToolHire", marks: 18 }
  - { name: "Task 2 – Create PowerToolHire and build the hire report", marks: 22 }
  - { name: "Task 3 – Service lookup, validation, returns and HTTP errors", marks: 20 }
  - { name: "Task 4 – Expose four REST operations", marks: 20 }
  - { name: "Section B – Six functional checks", marks: 20 }
---

# 5COSC019W | OBJECT ORIENTED PROGRAMMING

## MOCK PRACTICE EXAM M4

**100-minute mock practical | Tool Hire Pricing & Returns API**

**STUDENT PRACTICE PAPER • Entirely fictional. Written for this practice pack; NOT part of the live assessment and NOT a
prediction of it.**

## Exam instructions

- Individual timed practice: 100 minutes; maximum 100 marks. Challenge classification: between Simple and Moderate. A
  weekly price cap and a rounded-up fee, a filtered report with a sorted list and a count per group, validation with
  three error codes, and four REST operations including a DELETE.
- Use the starter project in this folder (`mock-papers/M4-toolhire`). Java 17 and the Maven Spring Boot project are
  required. Do not replace the parent class, DTO contracts or repository API unless a task explicitly tells you to.
- Sit it like the real thing: no notes, no lessons, no solutions while the timer runs.
- Save often. Keep the project compiling: a project that doesn't compile can't pass Section B.
- Section A = 80 marks across four programming tasks (18/22/20/20). Section B = 20 marks across six functional checks.
  Attempt every task, even if some parts don't work.

## Scenario

A tool hire shop rents tools out by the day. A **HandToolHire** pays a daily rate, but the shop never charges more than 5
days in any week. A **PowerToolHire** pays a daily rate plus a one-off safety-check fee that depends on the tool's
wattage. Each hire also has a risk level. The shop wants a report of its hires, filtered by risk, and a way to record a
tool coming back. All costs are integer **pence**. No external database is needed.

## Seed data

The repository already holds `HandToolHire(1, "TS-101", 9, 400)` and `HandToolHire(2, "TS-102", 3, 650)`.

Once you finish Task 2, add `PowerToolHire(3, "TS-103", 4, 900, 1800)` and `PowerToolHire(4, "TS-104", 2, 1200, 750)`
at the TODO in `HireRepository`.

## Files supplied

The starter (package `edu.practice.toolhire`) contains:

| Package      | Files                                                                                                                                                                  |
|--------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| (root)       | `ToolHireApplication` (port 8085)                                                                                                                                      |
| `model`      | `Hire` (abstract parent: `id`, `reference`, `days`, abstract `costPence()` and `riskLevel()`), `HandToolHire` (incomplete)                                             |
| `dto`        | `ApiError(code, message)`, `Quote(id, reference, days, riskLevel, costPence)`, `NewHandToolHire(id, reference, days, dailyRatePence)`, `HireReport(minRisk, count, totalPence, highestCostId, countByRisk, hires)` |
| `repo`       | `HireRepository`, an in-memory `ConcurrentHashMap` with `all`, `find`, `exists`, `save`, `delete` and a seed TODO                                                     |
| `service`    | `HireService` with TODO methods `quote`, `addHandTool`, `returnHire`, `report`                                                                                         |
| `controller` | `HireController` with `GET /api/hires` and a TODO for the rest                                                                                                         |
| `error`      | `HireNotFoundException`, `DuplicateHireException`, `ApiExceptionHandler` (TODO)                                                                                        |

Implement the stated TODOs. Create the second concrete model class, `PowerToolHire`, yourself. Use the repository seed
comment to add the sample objects after creating it.

## Assessment and marking

| Component                                  | Marks   | Assessed outcome             |
|--------------------------------------------|---------|------------------------------|
| Task 1 – First subclass                    | 18      | LO1 – OOP principles         |
| Task 2 – New subclass + object processing  | 22      | LO1 – OOP principles         |
| Task 3 – Service implementation and errors | 20      | LO2 – API implementation     |
| Task 4 – Controller/API integration        | 20      | LO2 – API implementation     |
| Section B – Functional testing             | 20      | LO3 – Running implementation |
| **Total**                                  | **100** |                              |

## Task 1 – Complete HandToolHire [18 marks, LO1]

- **4 marks:** keep `HandToolHire extends Hire`. Add a `private final int dailyRatePence` field and store it in the
  constructor, which already chains to `super(id, reference, days)`. Expose it through a public `getDailyRatePence()`.
- **6 marks:** `costPence()` = `dailyRatePence` × the number of **billable days**. Every full week of 7 days bills only
  5 days, and the days left over after the full weeks also bill at most 5. So 6 days bill 5, 7 days bill 5, 8 days bill
  6, and 13 or 14 days bill 10. The count must stay correct for any positive `int` number of days, including values
  close to `Integer.MAX_VALUE`.
- **2 marks:** `riskLevel()` returns 1 for every hand tool hire.
- **6 marks:** the constructor rejects `days ≤ 0` or `dailyRatePence ≤ 0` with `IllegalArgumentException`.
  `costPence()` uses `long` intermediate arithmetic and throws `IllegalArgumentException` if the cost does not fit in an
  `int`.

## Task 2 – Create PowerToolHire and build the hire report [22 marks, LO1]

- **7 marks:** create `PowerToolHire extends Hire` in `edu.practice.toolhire.model`, with a public constructor
  `(long id, String reference, int days, int dailyRatePence, int wattage)`, `private final int` fields
  `dailyRatePence` and `wattage`, and getters `getDailyRatePence()` and `getWattage()`.
- **7 marks:** `costPence()` = `dailyRatePence` × `days` + 150 for every **started** 500 W block of `wattage`. The
  wattage fee is charged once per hire, not per day. `riskLevel()` = 3 if `wattage` is **above** 1,500, otherwise 2.
  Reject `days ≤ 0`, `dailyRatePence ≤ 0`, `wattage ≤ 0`, and a cost above `Integer.MAX_VALUE` with
  `IllegalArgumentException`.
- **8 marks:** implement `HireService.report(minRisk)`:
    - build a `Quote` for every hire whose `riskLevel()` is **at least** `minRisk`, calling `costPence()` and
      `riskLevel()` through `Hire` references
    - sort by `costPence` DESC, then ID ASC
    - `count` = number of quotes, `totalPence` = the sum of their costs
    - `highestCostId` = the ID of the first quote in the sorted list, or `null` if the list is empty
    - `countByRisk` = a map from each risk level to how many listed hires have it, with keys in ascending order
      (a `TreeMap` does this)
    - return `HireReport(minRisk, count, totalPence, highestCostId, countByRisk, hires)`.

**Do not use `instanceof`, `getClass()` or any other concrete subclass check in `HireService`.** Add the two
PowerToolHire seed records to `HireRepository` once your class exists.

## Task 3 – Service lookup, validation, returns and HTTP errors [20 marks, LO2]

- **4 marks:** `quote(id)` returns `Quote(id, reference, days, riskLevel, costPence)` for the selected hire. An unknown
  ID raises `HireNotFoundException`.
- **6 marks:** `addHandTool(NewHandToolHire)` validates:
    - a positive ID
    - a non-blank reference, which is trimmed and stored in **upper case**
    - `days` from 1 to 60
    - `dailyRatePence` from 1 to 50,000 (both ranges inclusive)

  Invalid input raises `IllegalArgumentException` and nothing is saved. Valid input is saved, and the new
  `HandToolHire` is returned.
- **4 marks:** once the fields are valid, a duplicate ID or a reference that already exists (compare the trimmed
  reference, ignoring case) raises `DuplicateHireException`. The existing hire must not be replaced.
- **6 marks:**
    - `returnHire(id)` removes the hire from the repository and returns its final `Quote`. An unknown ID raises
      `HireNotFoundException`, so returning the same hire twice fails the second time.
    - `report` rejects a `minRisk` outside 1–3 with `IllegalArgumentException`.
    - `ApiExceptionHandler` maps:
        - `IllegalArgumentException` → HTTP 400 with `ApiError("BAD_REQUEST", message)`
        - `HireNotFoundException` → HTTP 404 with `ApiError("NOT_FOUND", message)`
        - `DuplicateHireException` → HTTP 409 with `ApiError("CONFLICT", message)`

## Task 4 – Expose four REST operations [20 marks, LO2]

- **4 marks:** `GET /api/hires/{id}/quote` returns the `Quote` for that hire (`@PathVariable`).
- **5 marks:** `POST /api/hires/hand` accepts a `NewHandToolHire` JSON body (`@RequestBody`) and returns **HTTP 201
  Created** with the created hire.
- **5 marks:** `GET /api/hires/report?minRisk=2` returns the `HireReport`. `minRisk` is a `@RequestParam` that
  **defaults to 1** when it is omitted.
- **4 marks:** `DELETE /api/hires/{id}` returns the hire and answers **HTTP 204 No Content** with an empty body.
- **2 marks:** every handler only delegates to `HireService`. No pricing, sorting, validation or repository access in
  the controller.

## Illustrative calculations and input

- **HandToolHire 1:** 9 days = 1 full week (bills 5) + 2 days = 7 billable days × 400 p = **2,800 p**.
  **HandToolHire 2:** 3 days × 650 p = **1,950 p**. Both are risk 1.
- **PowerToolHire 3:** 4 × 900 = 3,600, plus 1,800 W = 4 started 500 W blocks × 150 = 600, so **4,200 p**, risk 3.
  **PowerToolHire 4:** 2 × 1,200 = 2,400, plus 750 W = 2 blocks × 150 = 300, so **2,700 p**, risk 2.
- **report(1):** all four hires, sorted [3, 1, 4, 2] by cost. count 4, totalPence 11,650, highestCostId 3,
  countByRisk {1: 2, 2: 1, 3: 1}.
- **report(2):** [3, 4], totalPence 6,900, countByRisk {2: 1, 3: 1}. **report(3):** [3] only.
- **POST** hire 5, `" ts-105 "`, 14 days at 300 p: stored as `TS-105`. 14 days = 2 full weeks = 10 billable days, so
  **3,000 p**.
- **DELETE** hire 4: 204, then `GET /api/hires/4/quote` gives 404.

Expected shape of `GET /api/hires/report?minRisk=2`:

```json
{
  "minRisk": 2,
  "count": 2,
  "totalPence": 6900,
  "highestCostId": 3,
  "countByRisk": { "2": 1, "3": 1 },
  "hires": [
    { "id": 3, "reference": "TS-103", "days": 4, "riskLevel": 3, "costPence": 4200 },
    { "id": 4, "reference": "TS-104", "days": 2, "riskLevel": 2, "costPence": 2700 }
  ]
}
```

## REST operations to demonstrate

```
GET    /api/hires
GET    /api/hires/1/quote
GET    /api/hires/3/quote
GET    /api/hires/report?minRisk=2
GET    /api/hires/report
POST   /api/hires/hand   JSON {"id":5,"reference":" ts-105 ","days":14,"dailyRatePence":300}
DELETE /api/hires/4
```

`requests.http` in this folder has these and the error cases ready to run (IntelliJ Ultimate). With Community, use curl,
for example:

```
curl -i http://localhost:8085/api/hires/report?minRisk=2
curl -i -X POST http://localhost:8085/api/hires/hand -H "Content-Type: application/json" -d "{\"id\":5,\"reference\":\"TS-105\",\"days\":14,\"dailyRatePence\":300}"
curl -i -X DELETE http://localhost:8085/api/hires/4
```

## Section B – Six functional checks [20 marks, LO3]

Each functional check is scored when the running application shows the required output or behaviour. The checks are
independent of Section A source-code credit.

1. **3** – HandToolHire 1 (9 days at 400 p) quotes 2,800 pence with risk 1.
2. **3** – PowerToolHire 3 (4 days, 900 p, 1,800 W) quotes 4,200 pence with risk 3.
3. **3** – `report?minRisk=1` lists [3, 1, 4, 2], totals 11,650 pence, has highestCostId 3 and counts {1: 2, 2: 1, 3: 1}.
4. **3** – Without `minRisk` the report uses 1, `minRisk=2` and `minRisk=3` filter correctly, and repeated calls return
   identical results.
5. **4** – An unknown ID returns 404 `NOT_FOUND` (for GET and DELETE). A bad `minRisk` or an invalid POST returns 400
   `BAD_REQUEST`. A duplicate ID or reference returns 409 `CONFLICT`. Nothing invalid is stored.
6. **4** – A valid POST returns 201, and the new hire is quoted and reported in later requests. DELETE returns 204, and
   the hire is gone afterwards.

## Submission and final checks

- Start the application and exercise both normal and invalid cases using curl, Postman or the IntelliJ HTTP Client.
- In the real LBP you zip the complete Maven project folder (including `pom.xml`, sources, resources and any test
  files). Do not submit only `.java` files.
- Before submission, confirm that your ZIP contains the most recent source files and can be extracted successfully.

## How to sit and mark this mock

1. Set a **100-minute timer**. Work only in `mock-papers/M4-toolhire`. Use no hints, lessons or solutions until the
   timer ends.
2. When time is up, stop typing and mark it from the repo root:

   ```
   java marking/Mark.java m4 mock-papers/M4-toolhire
   ```

   On Windows: `marking\mark.cmd m4 mock-papers\M4-toolhire`.
3. The runner copies the marking tests into `src/test/java/marking`, runs them, and prints a mark per line, per task and
   out of 100. Read every `[ ]` line, then fix and re-mark if you want to practise the gaps.
4. No model answer ships with M4 yet: it was contributed (via PR #6) as a starter and marking tests only. Use the marker's `[ ]` lines to find gaps.
5. Practise the viva: explain out loud why `costPence()` is abstract in `Hire`, how your comparator puts the dearest
   hire first, why a `TreeMap` keeps `countByRisk` in order, and why DELETE answers 204 with no body.

**This is a fictional practice paper written for this pack. It is not the real exam and does not predict its content.
The score is an estimate from the rules stated above. Staff marking and the viva can differ.**
