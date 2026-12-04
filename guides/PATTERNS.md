---
id: patterns
title: LBP pattern sheet
compact: true
---

# LBP pattern sheet

> Every practice paper in this pack (P1–P3, M1–M3) uses the same skeleton with a new story on top. The names below (`Item`, `cost()`, `Plan`) are placeholders for the paper's own. These are patterns from the practice papers, not a prediction of the real exam. Notes are banned in the room.

## The shape of a paper

| Part | Marks | What it asks, almost every time |
|---|---|---|
| Task 1 | 18 | Finish a supplied subclass: one formula method and one priority method |
| Task 2 | 22 | Create the **one** new subclass, seed it, then write the service's plan or ranking method |
| Task 3 | 20 | Service: look up by ID (not found → 404), validate ranges and duplicates (→ 400), exception handler |
| Task 4 | 20 | Controller: GET a value by ID, POST that returns 201, GET a plan with query parameters and defaults |
| Functional checks | 20 | Tasks 1–4 again over HTTP, so one service bug usually costs marks **twice** |

## 1 · Abstract parent, one child to finish, one to create

```java
public class ItemB extends Item {                        // the one new class
    private final int extra;
    private final boolean flag;
    public ItemB(long id, int size, int extra, boolean flag) {
        super(id, size);                                 // first line: the parent sets its own fields
        this.extra = extra; this.flag = flag;
    }
    public int getExtra() { return extra; }              // a getter for each field
    public boolean isFlag() { return flag; }
    @Override public int cost() { /* pattern 2 */ }
    @Override public int priority() { return flag ? 5 : 2; }
}
```

Then **add the seed object at the repository TODO**, or the paper's worked examples can't pass.

## 2 · "Every started block": integer ceiling, safe maths

```java
long blocks = ((long) size + BLOCK - 1) / BLOCK;       // ceiling division, no double
long total  = blocks * RATE + (long) extra * PER_EXTRA + FIXED;
return Math.toIntExact(total);                         // throws ArithmeticException instead of wrapping
```

- "Started block" means 1–N is one block and N+1–2N is two. Ceiling of `a / b` is `(a + b - 1) / b`.
- Cast to `long` **before** you add or multiply: `(long) (a * b)` has already overflowed. Never `Math.ceil(a / b)` on two `int`s: `a / b` has already rounded down.

## 3 · Priority rules: first match wins

Write one `if` per rule in the paper's order, most specific first, and end with the "otherwise" value: `if (flag) return 4; if (size >= 60) return 3; return 1;`. "60 or more" is `>=` and "more than 60" is `>`. Check every boundary against the worked examples.

## 4 · Filter → sort → greedy walk (the Task 2 plan method)

```java
List<Item> list = repo.all().stream()
        .filter(i -> i.priority() >= minPriority)                    // 1. filter, if the paper asks
        .sorted(Comparator.comparingInt(Item::priority).reversed()   // 2. sort: key 1 DESC
                .thenComparingInt(Item::cost)                        //    key 2 ASC
                .thenComparingLong(Item::getId))                     //    ID ASC breaks ties
        .toList();
int remaining = budget;
List<Line> selected = new ArrayList<>();
List<Long> skipped = new ArrayList<>();
for (Item i : list) {                                                // 3. walk the WHOLE list
    if (i.cost() <= remaining && selected.size() < maxSlots) {       //    it fits (exact fit allowed)
        selected.add(new Line(i.getId(), i.getType(), i.priority(), i.cost()));
        remaining -= i.cost();
    } else {
        skipped.add(i.getId());                                      //    record it and keep going
    }
}
return new Plan(budget, budget - remaining, remaining, selected, skipped);
```

- "Fits" means `cost <= remaining`. Flip it to `>=` and nothing is ever selected.
- Don't `break` at the first item that doesn't fit, because a later, smaller one may still fit.
- `.reversed()` reverses the whole comparator chained **before** it, so put it straight after the first key.
- Two limits (for example length and weight)? Both must fit: `a <= remA && b <= remB`, then subtract both.
- Items removed by the filter go in **neither** list. Items that don't fit go in `skipped`, in the order you looked at them.
- Call `cost()` and `priority()` through the parent type. Don't use `instanceof` or `getClass()`: the marker scans for them.

## 5 · Service guard clauses

```java
public int cost(long id) {
    Item i = repo.find(id);
    if (i == null) throw new ItemNotFoundException(id);                       // → 404
    return i.cost();
}
public Item add(NewItemB body) {
    if (body.getId() < 1 || body.getId() > 10_000)
        throw new IllegalArgumentException("id out of range");               // → 400
    // ...one check per field, copied exactly from the paper's ranges...
    if (repo.exists(body.getId())) throw new IllegalArgumentException("duplicate id");
    Item i = new ItemB(body.getId(), body.getSize(), body.getExtra(), body.isFlag());
    repo.save(i);                                                             // save only after every check
    return i;
}
```

Validate the plan parameters the same way (budget > 0, slots ≥ 1, priority in range) **before** doing any work. "1–10,000" includes both ends.

## 6 · Controller and exception handler

```java
@GetMapping("/{id}/cost")
public CostReading cost(@PathVariable long id) { return new CostReading(service.cost(id)); }
@PostMapping
@ResponseStatus(HttpStatus.CREATED)                                          // 201, not 200
public Item add(@RequestBody NewItemB body) { return service.add(body); }
@GetMapping("/plan")
public Plan plan(@RequestParam int budget,
                 @RequestParam(defaultValue = "3") int maxSlots,             // optional → defaultValue
                 @RequestParam(defaultValue = "0") int minPriority) {
    return service.plan(budget, maxSlots, minPriority);
}
@ExceptionHandler(ItemNotFoundException.class)            // in the @RestControllerAdvice class
public ResponseEntity<ErrorResponse> notFound(ItemNotFoundException e) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("NOT_FOUND", e.getMessage()));
}
// ...and the same for IllegalArgumentException → HttpStatus.BAD_REQUEST, "BAD_REQUEST"
```

Return the supplied response class, not a `Map` (a map needs its full type, `Map<String, Integer>`, never `HashMap<>`). The controller only passes values through: every business `if` belongs in the service.

## The mistakes that cost the most

1. **The fit comparison the wrong way round:** `selected` comes back empty, which costs Task 2 and most of the functional checks.
2. **`break`** where the paper says skip and keep going, or **forgetting to seed** the new subclass.
3. **A `double` ceiling**, a **late `long` cast**, or **`instanceof`/`getClass()`** in the service.
4. **Saving before validating**, a POST **without `CREATED`** (it returns 200), or an optional parameter **without `defaultValue`** (leaving it out gives 400).
5. **Changing supplied classes** (IntelliJ's "Convert to record", repository signatures), so the marking tests stop compiling.
6. **One compile error scores zero.** Comment out a broken method rather than leave it broken.

## Last check before you ZIP: test it like the examiner

1. The app starts and Swagger UI opens. GET the value for each seeded ID: it matches the paper's worked example. An unknown ID gives 404 with the error body.
2. The plan with the paper's example parameters matches its `selected` and `skipped` lists. If `selected` is empty, check the fit comparison first. Leaving out the optional parameters still gives 200.
3. A bad POST gives 400 and isn't in the list. A good POST gives 201 and then appears in the list and the plan.
