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
