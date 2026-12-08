# Generics and Exception Handling Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage.

## Generics

### P021 - Implement a Generic Pair
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P021_GenericPair.java`
Problem Statement: Implement an immutable generic `Pair<K, V>` with typed accessors and value-based `equals`/`hashCode`.
Sample Input and Expected Output: `new Pair<String, Integer>("age", 4)` -> key `"age"`, value `4`.
Edge Cases: Null components; pairs with equal values; different generic component types.
Expected Concepts: Type parameters, immutability, `equals` and `hashCode`.
Expected Time / Space Complexity: O(1) access; O(1) object storage.
Follow-Up Questions: How could a wildcard make a consumer API more flexible?

### P118 - Build a Type-Safe In-Memory Repository
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P118_TypedInMemoryRepository.java`
Problem Statement: Implement a reusable `InMemoryRepository<T, ID>` that extracts a non-null identifier from each non-null entity, stores entities by identifier, and supports save-or-replace, lookup, deletion, and retrieval of an unmodifiable snapshot. Use a generic identifier extractor without raw types or unchecked casts.
Sample Input and Expected Output: A repository of `Customer` keyed by `Long`; save customer `id=7`, then find `7` -> that customer; save a replacement with `id=7` -> lookup returns the replacement and the snapshot contains one entry.
Edge Cases: Null extractor, entity, or identifier is rejected; lookup and delete of missing IDs; replacing an existing ID; distinct entity and ID types; snapshot cannot mutate repository contents.
Expected Concepts: Multiple type parameters, `Function<? super T, ? extends ID>`, type-safe APIs, `Optional`, encapsulation, map key equality.
Expected Time / Space Complexity: Expected O(1) save, lookup, and deletion; O(n) snapshot creation; O(n) storage for n entities.
Follow-Up Questions: How would you add thread safety without leaking mutable state? What API changes would support composite identifiers?

### Q-GEN-001 - Wildcard Variance
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Explain when `? extends T` and `? super T` are appropriate in a collection API.
Key Answer Points: `extends` is useful when reading values as T; `super` is useful when adding T values; apply PECS while accounting for null and exact type needs.
Common Mistakes: Treating wildcards as interchangeable with type parameters; assuming an extends collection accepts arbitrary T values.
Follow-Up Questions: Why can `List<Integer>` not be assigned to `List<Number>`?

### Q-GEN-002 - Generic API Compatibility
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A library API exposes raw types and unchecked casts. How would you migrate it to generics without breaking existing callers?
Key Answer Points: Introduce typed overloads or adapters; inspect erasure and binary signatures; isolate unavoidable unchecked operations with narrow validation; deprecate raw APIs in stages.
Common Mistakes: Assuming generic type parameters exist at runtime; broad unchecked casts.
Follow-Up Questions: What is type erasure, and how does it affect overloads?

### P218 - Implement a Type-Safe Heterogeneous Favorites Container
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Files: `src/java8/withoutstream/advanced/P218_TypeSafeFavoritesContainer.java`
Problem Statement: Implement a container that stores and retrieves one favorite value for each runtime `Class<T>` key through type-safe `put`, `get`, and `remove` methods. Validate keys and values at the boundary, and return `Optional<T>` for missing entries. Do not use raw types or unchecked casts.
Sample Input and Expected Output: Store `Integer.class -> 42` and `String.class -> "java"`; retrieve them with their class tokens -> `Optional[42]` and `Optional["java"]`.
Edge Cases: Null class tokens and values are rejected; missing key returns empty; replacing a key returns the latest value; a value inconsistent with a raw/misused class token is rejected; generic parameterized types share the same runtime class token and are not distinct keys.
Expected Concepts: Bounded generic methods, class tokens, `Class.cast`, erasure, heterogeneous type-safe maps, runtime validation.
Expected Time / Space Complexity: Expected O(1) time per operation and O(k) space for k stored class tokens.
Follow-Up Questions: Why can `List<String>` and `List<Integer>` not be separate keys using only `Class<T>`? How could a richer type-token abstraction represent parameterized types?

## Exception Handling

### P022 - Parse Input with Explicit Failure Behavior
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P022_ParsePositiveInteger.java`
Problem Statement: Implement a method that parses a positive integer string, rejects null, blank, non-numeric, zero, and negative input, and reports invalid input explicitly.
Sample Input and Expected Output: `"42"` -> `42`; `"0"` -> documented validation failure.
Edge Cases: Null; whitespace; overflow; signs; non-digit characters.
Expected Concepts: `NumberFormatException`, validation, exception contracts.
Expected Time / Space Complexity: O(n) time and O(1) auxiliary space for n input characters.
Follow-Up Questions: When should a method return a result type instead of throwing?

### P119 - Implement a Bounded Retry Executor
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P119_RetryExecutor.java`
Problem Statement: Implement a generic retry executor for a `Callable<T>` with a positive maximum attempt count and a predicate that identifies retryable exceptions. Return the successful value; immediately propagate a non-retryable exception unchanged; if all attempts fail retryably, throw a `RetryExhaustedException` whose cause is the final failure and whose suppressed exceptions contain earlier failures in attempt order. On `InterruptedException`, restore the thread's interrupt flag and propagate immediately without retrying. Do not catch `Error`.
Sample Input and Expected Output: With maximum attempts `3`, two retryable failures followed by return value `"ok"` -> `"ok"` after three calls; three retryable failures -> `RetryExhaustedException` with the third failure as cause and the first two failures suppressed.
Edge Cases: Null callable or retry predicate and non-positive attempt count are rejected before invoking the task; immediate success; non-retryable first failure; exhaustion; interruption; `Error` is not caught or retried.
Expected Concepts: Checked-exception contracts, generic return values, retry classification, causal chains, suppressed exceptions, interruption handling.
Expected Time / Space Complexity: O(a) time for a attempts, excluding callable work; O(a) additional space to retain prior failures.
Follow-Up Questions: How would you add bounded backoff and jitter? How can retrying a non-idempotent operation cause duplicate side effects?

### Q-EXCEPTION-001 - Checked and Unchecked Exceptions
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How do checked exceptions differ from unchecked exceptions, and what should guide an API's choice?
Key Answer Points: Checked exceptions are compiler-enforced in declarations/handling; unchecked exceptions derive from `RuntimeException`; choose based on recoverability, caller responsibility, and API semantics.
Common Mistakes: Catching `Exception` broadly; using exceptions for routine branching.
Follow-Up Questions: Why should exceptions preserve causal context?

### Q-EXCEPTION-002 - Preserving Errors Across Service Boundaries
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A service catches every exception and returns an empty result, hiding database outages as successful responses. How would you redesign error handling?
Key Answer Points: Separate expected absence from failures; propagate or translate exceptions with causes; map failures to explicit API errors; log contextual identifiers without sensitive data; add failure-path tests and alerting.
Common Mistakes: Success-shaped fallbacks; swallowing causes; logging and rethrowing at every layer.
Follow-Up Questions: How should retryable failures be distinguished from permanent failures?

### P219 - Preserve Failures Across Resource Cleanup
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P219_ResourceFailurePropagation.java`
Problem Statement: Implement a resource execution utility that acquires two `AutoCloseable` resources in order, runs a callback with both, and closes acquired resources in reverse order even when acquisition or execution fails. Translate the primary checked failure into a `JobExecutionException` whose cause is the original failure. Preserve close failures as suppressed exceptions on that cause using Java try-with-resources ordering; when execution succeeds but closing fails, still report a `JobExecutionException` with the close failure as its cause. Never report success if acquisition, execution, or cleanup failed.
Sample Input and Expected Output: Callback throws `IOException("work")`; second and first resource close throw `"close-second"` and `"close-first"` -> `JobExecutionException` with cause `"work"`; the cause has suppressed failures in order `["close-second", "close-first"]`.
Edge Cases: Successful operation and cleanup; callback failure alone; close failure alone; callback plus one or both close failures; second acquisition failure still closes the first resource; first acquisition failure closes nothing; preserve exact causes and suppressed ordering.
Expected Concepts: Try-with-resources, `AutoCloseable`, reverse-order cleanup, exception translation, causal chains, suppressed exceptions, partial acquisition.
Expected Time / Space Complexity: O(1) orchestration time and O(1) auxiliary space, excluding acquisition, callback, and cleanup work.
Follow-Up Questions: What exception is primary when resource acquisition fails and an earlier resource also fails to close? How should fatal `Error` instances be handled?
