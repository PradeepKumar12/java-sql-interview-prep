# Java 17 and Java 21 Feature Questions

Each feature has Basic, Intermediate, and Advanced coverage. Version statements refer to finalized features.

## Records

### Q-JAVA17-RECORDS-001 - Record Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What boilerplate does a Java record provide, and when should a record be used?
Key Answer Points: Records provide component fields, accessors, canonical constructor, `equals`, `hashCode`, and `toString`; they are transparent data carriers and are final.
Common Mistakes: Assuming records are deeply immutable when a component references a mutable object.
Follow-Up Questions: Can a record declare additional methods?

### Q-JAVA17-RECORDS-002 - Compact Constructor Validation
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How can a record validate or normalize components in its compact constructor?
Key Answer Points: A compact constructor can validate parameters and assign normalized values; implicit component assignments happen after its body.
Common Mistakes: Writing assignments as if component fields were initialized before compact-constructor validation.
Follow-Up Questions: How can defensive copies protect mutable components?

### Q-JAVA17-RECORDS-003 - Record Suitability
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A framework entity requires mutable identity and a no-argument construction lifecycle. Should it be converted to a record?
Key Answer Points: Evaluate framework and domain semantics; records are final and value-oriented, with final components; use them for suitable data carriers, not as a mechanical replacement for mutable entities.
Common Mistakes: Choosing records solely to reduce lines of code.
Follow-Up Questions: How do records interact with serialization and persistence frameworks?

## Sealed Classes

### Q-JAVA17-SEALED-001 - Sealed Type Purpose
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does a sealed class or interface control?
Key Answer Points: It restricts which types may directly extend or implement it using a permitted-subtype declaration; direct subtypes must declare an allowed finality form.
Common Mistakes: Treating sealed as an enum replacement in every case.
Follow-Up Questions: What are `final` and `non-sealed` options?

### Q-JAVA17-SEALED-002 - Permitted Subtype Rules
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What relationship must a permitted subtype declare, and how do package/module boundaries matter?
Key Answer Points: A direct subtype must be listed or otherwise permitted according to the declaration rules and be `final`, `sealed`, or `non-sealed`; named-module and unnamed-module placement rules apply.
Common Mistakes: Assuming any package can freely add a subtype.
Follow-Up Questions: How can sealed hierarchies support exhaustive handling?

### Q-JAVA17-SEALED-003 - Evolving a Sealed API
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A library wants external plugins to extend a hierarchy that is currently sealed. What compatibility and extensibility choices are available?
Key Answer Points: Reassess the closed-world requirement; expose a `non-sealed` extension point or revise the hierarchy deliberately; evaluate compatibility, exhaustive switches, and module boundaries.
Common Mistakes: Removing sealing without reviewing downstream assumptions.
Follow-Up Questions: When is an open interface preferable?

## Switch Expressions

### Q-JAVA17-SWITCH-001 - Switch Expression Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: How does a switch expression differ from a traditional switch statement?
Key Answer Points: It produces a value, supports arrow labels, and must be exhaustive for its type/context; `yield` supplies a value from a block case.
Common Mistakes: Forgetting `yield` in a block case that returns a value.
Follow-Up Questions: Which Java version finalized switch expressions?

### Q-JAVA17-SWITCH-002 - Fall-Through and Exhaustiveness
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why do arrow-form cases avoid traditional fall-through, and when must a switch expression handle every possible value?
Key Answer Points: Arrow rules execute only their selected arm; exhaustiveness depends on the selector type and whether a default or all enum/sealed alternatives are covered.
Common Mistakes: Assuming traditional colon labels and arrow labels have identical control flow.
Follow-Up Questions: What happens when a new enum constant is added?

### Q-JAVA17-SWITCH-003 - Pattern Switch Migration
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A Java 21 service uses pattern matching in switch over a sealed hierarchy. How would you evolve the hierarchy without silently changing dispatch behavior?
Key Answer Points: Review exhaustive cases and null behavior; add explicit handling for new variants; compile and test callers against the new hierarchy; avoid relying on a catch-all that hides required behavior.
Common Mistakes: Confusing Java 17 preview pattern-switch behavior with Java 21 finalized behavior.
Follow-Up Questions: How does a guarded pattern affect matching order?

## Text Blocks

### Q-JAVA17-TEXTBLOCKS-001 - Text Block Syntax
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What readability problem do Java text blocks address?
Key Answer Points: They provide multiline string literals with less escaping and incidental indentation handling; finalized in Java 15.
Common Mistakes: Assuming a text block automatically escapes SQL or HTML data.
Follow-Up Questions: How is the closing delimiter position significant?

### Q-JAVA17-TEXTBLOCKS-002 - Incidental Indentation
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How does Java determine incidental indentation in a text block?
Key Answer Points: Indentation is derived from the content lines and closing delimiter; whitespace can affect the resulting string and should be tested when significant.
Common Mistakes: Assuming source indentation always appears unchanged at runtime.
Follow-Up Questions: How can `stripIndent` differ from text-block processing?

### Q-JAVA17-TEXTBLOCKS-003 - Safe Query Construction
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A developer replaces concatenated SQL with a text block but still inserts user input directly. What security issue remains?
Key Answer Points: Text blocks affect source readability only; parameterize values with prepared statements and validate identifiers/clauses separately.
Common Mistakes: Treating multiline literals as SQL sanitization.
Follow-Up Questions: Which query elements cannot be bound as ordinary parameters?

## Virtual Threads

### Q-JAVA21-VTHREAD-001 - Virtual Thread Purpose
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What workload are virtual threads in Java 21 designed to make easier?
Key Answer Points: They support high numbers of mostly-blocking tasks with a thread-per-task style; they do not make CPU-bound work faster by themselves.
Common Mistakes: Treating virtual threads as faster CPU threads.
Follow-Up Questions: How do virtual and platform threads differ in scheduling?

### Q-JAVA21-VTHREAD-002 - Pinning and Blocking
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What should be investigated if a virtual-thread application has carrier-thread pinning or unexpectedly low throughput?
Key Answer Points: Examine blocking while holding monitors/native calls and JDK-specific pinning diagnostics; use supported synchronization patterns and benchmark on the target JDK.
Common Mistakes: Assuming every blocking operation always unmounts identically across JDK releases.
Follow-Up Questions: Which Java 21 diagnostics can reveal pinning?

### Q-JAVA21-VTHREAD-003 - Virtual Thread Adoption
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A service switches a bounded platform-thread pool to one virtual thread per request and overloads its database. How should the migration be corrected?
Key Answer Points: Virtual threads reduce thread cost but not downstream capacity; retain semaphores/bulkheads, timeouts, rate limits, and database connection limits; load-test and observe resource use.
Common Mistakes: Removing backpressure because threads are cheaper.
Follow-Up Questions: Which tasks still benefit from bounded CPU executors?

## Pattern Matching

### Q-JAVA21-PATTERN-001 - Pattern Matching for `instanceof`
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What boilerplate does pattern matching for `instanceof` remove?
Key Answer Points: It combines type test and conditional binding of a variable; finalized in Java 16; the pattern variable has a restricted flow scope.
Common Mistakes: Using the variable outside its valid flow scope.
Follow-Up Questions: How does negated pattern flow analysis work?

### Q-JAVA21-PATTERN-002 - Pattern Matching for Switch
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How does Java 21 pattern matching for switch improve dispatch over a type-check chain?
Key Answer Points: It supports type patterns and guarded cases in switch, improves readability, and can be exhaustive for sealed hierarchies; ordering and dominance rules matter.
Common Mistakes: Treating preview-era syntax as finalized without checking version.
Follow-Up Questions: What is a dominated case label?

### Q-JAVA21-PATTERN-003 - Exhaustive Domain Handling
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A sealed domain hierarchy gains a new subtype and several switches use pattern matching. How should teams detect and handle incomplete business behavior?
Key Answer Points: Use exhaustive switches where possible; compile all consumers; define explicit handling for each new subtype and test behavior; avoid broad defaults that mask omissions.
Common Mistakes: Assuming compiler exhaustiveness replaces domain-level tests.
Follow-Up Questions: How can versioned modules coordinate hierarchy changes?

## Sequenced Collections

### Q-JAVA21-SEQUENCED-001 - Sequenced Collection APIs
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What common operations do Java 21 sequenced collection interfaces expose?
Key Answer Points: They model encounter order and provide uniform first, last, and reversed-view operations; they do not make unordered collections ordered automatically.
Common Mistakes: Assuming every collection implementation has a meaningful sequence.
Follow-Up Questions: Which interfaces were added in Java 21?

### Q-JAVA21-SEQUENCED-002 - Reversed View Semantics
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What should a caller consider when using a sequenced collection's reversed view?
Key Answer Points: It presents reverse encounter order and may be a view rather than a copy; mutation and backing-collection behavior should follow the API contract.
Common Mistakes: Assuming reverse always allocates a detached copy.
Follow-Up Questions: How can view semantics affect concurrent modification?

### Q-JAVA21-SEQUENCED-003 - Collection API Migration
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A library replaces custom first/last helpers with sequenced collection APIs. How would you preserve compatibility for callers using unordered implementations?
Key Answer Points: Verify the runtime implementation supports meaningful encounter order; document preconditions; preserve old behavior where needed and avoid promising order for unordered sources.
Common Mistakes: Treating an API method's availability as proof that input order is deterministic.
Follow-Up Questions: How should a method express that it requires an ordered collection?

## Coding Questions

### P001 - Build an Employee Record Summary
Status: Completed
Java Version: 17
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files:
- `src/java17/records/P001_EmployeeRecordSummary.java`

Problem Statement:
Create a Java record named `EmployeeRecord` with a non-empty `id`, non-empty `name`, and a department. Implement a compact constructor that normalizes a trimmed name and department, rejects null or blank names and departments, and rejects a null or blank id. Write a method that formats a single employee as `"id | name | department"`. The class containing `main` should build two employees and print their summaries and a final message showing that record equality works for two records with identical components.

Sample Input and Expected Output:
Input: `("E-100", "  Alice  ", "  Engineering ")` and `("E-101", "Bob", "Finance")`.
Expected output:
`E-100 | Alice | Engineering`
`E-101 | Bob | Finance`
`Equal employee records: true`

Edge Cases:
Blank or null components must fail with `IllegalArgumentException`; null is not a valid component. An employee with no department must be rejected. Duplicate component values must still produce equal record objects.

Expected Concepts:
Java 17 records, record components and accessors, compact constructors, normalization, generated `equals`, `hashCode`, and `toString`.

Expected Time / Space Complexity:
O(1) time and O(1) auxiliary space per employee.

Key Answer Points:
Use the record component names directly for accessors, validate and normalize only in the compact constructor, and do not add mutable state to the record. Demonstrate that records are final and that value equality is generated from all components.

Follow-Up Questions:
How would a record protect a caller from a mutable component reference? Which validation belongs in the class containing `main` versus the record constructor?

### P100 - Generate a Parameterized SQL Text Block
Status: Completed
Java Version: 17
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files:
- `src/java17/textblocks/P100_ParameterizedOrderQuery.java`

Problem Statement:
Write a program that defines an order-search text block with an SQL-like multiline query and uses placeholder tokens rather than concatenating user values. Read one order id and one status from an input source, then show that the text block is formatted consistently and that a `PreparedStatement`-style binding list contains exactly those values. Because JDBC types and drivers are outside this basic implementation, model binding with a `Map<Integer, String>` or list and define the output clearly.

Sample Input and Expected Output:
Input: `ORD-42`, `SHIPPED`.
Expected output:
`SELECT o.order_id, o.status`
`FROM orders o`
`WHERE o.order_id = ? AND o.status = ?`
`Bindings: [ORD-42, SHIPPED]`

Edge Cases:
Empty input must reject with `IllegalArgumentException`; SQL text must not contain raw input; repeated binding values must remain in first and second parameter positions; text-block indentation must not leak incidental spaces into the SQL template.

Expected Concepts:
Java 17 text blocks, closing-delimiter indentation, whitespace normalization, parameter binding, and safe SQL construction.

Expected Time / Space Complexity:
O(n) time to normalize or print the template, where n is its character count, and O(n) output storage.

Key Answer Points:
Keep the text block as a constant, use `?` placeholders, and maintain binding order separately. Explain that text blocks improve readability but do not escape or sanitize SQL values.

Follow-Up Questions:
Why cannot a table name or column name be supplied through an ordinary JDBC parameter? How would `stripIndent` and `translateEscapes` affect this template?

### P200 - Calculate a Sealed Payment Plan
Status: Completed
Java Version: 17
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files:
- `src/java17/switchexpressions/P200_PaymentPlanCalculator.java`

Problem Statement:
Model a sealed `PaymentPlan` hierarchy with permitted variants `MonthlyPlan`, `AnnualPlan`, and `PromoPlan`. `MonthlyPlan` has a monthly amount and months; `AnnualPlan` has an annual amount and a discount percentage; `PromoPlan` has a base amount and a discount percentage. Implement a switch expression that calculates the effective total. Throw `IllegalArgumentException` for negative amounts or invalid percentages. Print one summary for each plan.

Sample Input and Expected Output:
Input:
`MonthlyPlan(120.0, 12)`
`AnnualPlan(1000.0, 10)`
`PromoPlan(250.0, 20)`
Expected output:
`MonthlyPlan: 1440.0`
`AnnualPlan: 900.0`
`PromoPlan: 200.0`

Edge Cases:
Zero-month monthly plans must produce zero; negative amounts or percentages outside 0 through 100 must be rejected; null plan values must be rejected; adding an unsupported subtype must remain blocked by the sealed hierarchy unless the hierarchy is intentionally revised.

Expected Concepts:
Java 17 sealed classes, records, switch expressions, arrow labels, exhaustive domain handling, and type-safe arithmetic.

Expected Time / Space Complexity:
O(1) time and O(1) auxiliary space per plan.

Key Answer Points:
Declare every permitted direct subtype as `final`, `sealed`, or `non-sealed`; use pattern-independent fields or accessor records; use one switch expression arm per variant and `yield` only when a block arm requires it.

Follow-Up Questions:
What compatibility impact would a new permitted subtype have on switches in downstream modules? How would a `non-sealed` subtype alter exhaustiveness reasoning?

### P001 - Run Concurrent Loan Tasks with Virtual Threads
Status: Completed
Java Version: 21
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files:
- `src/java21/virtualthreads/P001_VirtualThreadLoanTasks.java`

Problem Statement:
Create a Java 21 program that uses virtual threads to submit and wait for at least six simulated loan checks. Each task sleeps briefly and then returns a status string containing its loan id and `"APPROVED"` or `"DECLINED"`. Print results in task-submission order. The program must handle interruption and complete normally if every task finishes.

Sample Input and Expected Output:
Input: loan ids `L-100` through `L-105` with deterministic even-index approval.
Expected output:
`L-100 -> APPROVED`
`L-101 -> DECLINED`
`L-102 -> APPROVED`
`L-103 -> DECLINED`
`L-104 -> APPROVED`
`L-105 -> DECLINED`

Edge Cases:
An empty loan-id list must produce no tasks and print `No loan checks to run`; duplicate ids must remain separate task submissions; interruption must restore the interrupt status and return or rethrow a controlled exception.

Expected Concepts:
Java 21 virtual threads, `ExecutorService`, `Executors.newVirtualThreadPerTaskExecutor`, `Callable`, `Future`, task ordering, and interruption.

Expected Time / Space Complexity:
O(n) submission and result collection time for n tasks; O(n) storage for futures and results.

Key Answer Points:
Create one virtual-thread task per loan check and collect `Future` values in submission order. `join` or `get` is for waiting, not CPU parallelism; virtual threads reduce thread cost for blocked task-per-request workloads.

Follow-Up Questions:
What changes if tasks perform CPU-bound cryptographic work? Which bounded executor or downstream semaphore would protect a database pool?

### P100 - Classify a Shipment with Pattern Matching
Status: Completed
Java Version: 21
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files:
- `src/java21/patternmatching/P100_ShipmentStatusMatcher.java`

Problem Statement:
Use Java 21 pattern matching for `instanceof` and switch with a sealed `Shipment` hierarchy: `TruckShipment`, `AirShipment`, and `RailShipment`. Each subtype exposes a route or handling attribute. Write a method that returns a string explaining how to route each shipment and returns `"UNKNOWN"` for null. Use a pattern variable to demonstrate flow typing and a guarded switch pattern for high-priority `AirShipment` cases.

Sample Input and Expected Output:
Input: `TruckShipment("DELHI-MUMBAI")`, `AirShipment("PRIORITY")`, `RailShipment("COAL")`, `null`.
Expected output:
`Road route: DELHI-MUMBAI`
`Priority air handling`
`Rail freight: COAL`
`UNKNOWN`

Edge Cases:
Null must not be matched as a subtype; blank route or handling values must be rejected by constructors or normalize to a documented empty result; an unknown runtime object must be rejected or handled explicitly even though the sealed hierarchy limits direct subtypes.

Expected Concepts:
Java 21 finalized pattern matching for `instanceof`, type patterns and guarded patterns in switch, sealed exhaustive switching, and null handling.

Expected Time / Space Complexity:
O(1) time and O(1) auxiliary space per shipment.

Key Answer Points:
Use one type pattern per sealed variant, retain pattern variables only within their flow scope, and place specific patterns before broad patterns. Handle `null` explicitly rather than relying on implicit fall-through.

Follow-Up Questions:
What happens if a broad `Object` pattern precedes a later subtype pattern? How is exhaustiveness affected if the hierarchy gains a fourth permitted subtype?

### P200 - Audit Reversed Encounter Order
Status: In Progress
Java Version: 21
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files:
- `src/java21/sequencedcollections/P200_SequencedCollectionAudit.java`

Problem Statement:
Implement a Java 21 utility for a `SequencedCollection<String>` that reports the first and last elements, removes the last element if it matches a supplied audit suffix, and returns a reversed-view snapshot for reporting. The utility must support `LinkedHashSet` and `ArrayList` where each implementation can expose a meaningful encounter order. Preserve the backing collection's mutation semantics through the approved API and document that the utility does not guarantee order for unordered collections.

Sample Input and Expected Output:
Input: `["audit-1", "audit-2", "audit-3"]`, remove suffix `audit-3`.
Expected output:
`First: audit-1`
`Last: audit-2`
`Reversed: [audit-2, audit-1]`

Edge Cases:
An empty collection must return `null` or a documented `Optional.empty()` for first and last; a missing suffix must leave the collection unchanged; duplicate strings must be represented once for set inputs and may remain repeated for list inputs; the reversed view must not be edited as a detached copy unless the implementation contract permits it.

Expected Concepts:
Java 21 `SequencedCollection`, first and last operations, reversed views, collection implementation encounter order, optional handling, and mutation semantics.

Expected Time / Space Complexity:
O(1) time for first/last and suffix removal on typical ArrayList/LinkedHashSet?; O(n) time to build the reversed reporting snapshot and O(n) auxiliary space.

Key Answer Points:
Use `SequencedCollection` so first, last, and reversed-view operations are expressed through a common API, but verify that the concrete implementation has a meaningful encounter order. Do not pass `HashSet` and claim deterministic sequence behavior.

Follow-Up Questions:
How does `reversed()` differ from sorting into descending order? What happens to a reversed view if the backing collection is structurally modified during iteration?
