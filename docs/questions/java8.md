# Java 8 Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage. Output snippets are unverified until run by the Java coding agent.

## Streams

### P023 - Group Employees by Department Using Streams
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/usingstream/basic/P023_GroupEmployeesByDepartmentUsingStream.java`, `src/common/data/EmployeeData.java`, `src/common/model/Department.java`, `src/common/model/Employee.java`, `src/common/model/Project.java`
Problem Statement: Given employees with name and department, return a map from department to employee names using Java 8 streams.
Sample Input and Expected Output: Employees in `"Sales"` and `"Engineering"` -> each department maps to its names.
Edge Cases: Empty input; null list or fields; duplicate names; deterministic ordering requirements.
Expected Concepts: `stream`, `Collectors.groupingBy`, `Collectors.mapping`.
Expected Time / Space Complexity: O(n) expected time and O(n) output space.
Follow-Up Questions: How would you count employees per department? How can the result preserve department encounter order?

### Q-JAVA8-STREAMS-002 - Intermediate and Terminal Operations
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What prints, and why is the stream consumed only once?
```java
import java.util.Arrays;
import java.util.List;
public class StreamUse {
    public static void main(String[] args) {
        List<Integer> values = Arrays.asList(1, 2, 3, 4);
        long count = values.stream().filter(v -> v % 2 == 0).count();
        System.out.println(count);
    }
}
```
Output: not verified
Key Answer Points: `filter` is intermediate and lazy; `count` is terminal and triggers traversal; the resulting stream cannot be reused.
Common Mistakes: Expecting intermediate operations to run before a terminal operation.
Follow-Up Questions: When should `map` be used instead of `flatMap`?

### Q-JAVA8-STREAMS-003 - Parallel Stream Regression
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A developer changes a sequential pipeline to `parallelStream()` and sees slower, inconsistent results because the lambda updates shared state. How would you correct and evaluate it?
Key Answer Points: Remove shared mutable side effects; use reduction or collectors with correct combiner semantics; benchmark representative input and workload; check ordering, thread-safety, common-pool interference, and task granularity.
Common Mistakes: Assuming parallel is always faster; using a non-thread-safe accumulator.
Follow-Up Questions: When is `forEachOrdered` necessary?

## Optional

### Q-JAVA8-OPTIONAL-001 - Optional Purpose
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What problem does `Optional` represent, and where is it commonly appropriate in Java 8 APIs?
Key Answer Points: It represents a possibly absent return value and encourages explicit absence handling; it is generally most useful as a return type, not as a universal field/parameter wrapper.
Common Mistakes: Calling `get()` without checking; using Optional to replace every null.
Follow-Up Questions: Compare `orElse` and `orElseGet`.

### Q-JAVA8-OPTIONAL-002 - Eager and Lazy Defaults
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: When does `orElse` evaluate its argument compared with `orElseGet`?
Key Answer Points: `orElse` evaluates its argument before the call; `orElseGet` invokes its supplier only when empty.
Common Mistakes: Using an expensive `orElse` expression assuming it is lazy.
Follow-Up Questions: What should an empty Optional from a repository mean?

### Q-JAVA8-OPTIONAL-003 - Optional Misuse in a Domain Model
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A codebase stores `Optional` fields, serializes them, and passes nested optionals through service layers. How would you simplify the model without losing explicit absence semantics?
Key Answer Points: Use Optional primarily at API return boundaries; model required/optional domain state clearly; flatten transformations; account for serialization and framework conventions.
Common Mistakes: Adding wrappers that obscure rather than clarify invariants.
Follow-Up Questions: How should a PATCH request distinguish absent from explicit null?

## Lambda

### Q-JAVA8-LAMBDA-001 - Lambda Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is a lambda expression, and what target type is required?
Key Answer Points: A lambda provides an implementation for a functional interface's abstract method; its target type supplies parameter and return typing.
Common Mistakes: Treating a lambda as an anonymous class with identical `this` semantics.
Follow-Up Questions: What does effectively final mean?

### Q-JAVA8-LAMBDA-002 - Captured Local Variables
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why must a captured local variable be final or effectively final in Java 8?
Key Answer Points: Captured locals are copied into the lambda context and must not change after capture; mutable shared state requires an explicit safe design.
Common Mistakes: Using a mutable one-element array to bypass the rule without considering concurrency.
Follow-Up Questions: How does `this` inside a lambda differ from an anonymous inner class?

### Q-JAVA8-LAMBDA-003 - Side Effects in Callbacks
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A callback mutates a shared collection and is reused by both sequential and parallel code paths. How would you make the contract safe and predictable?
Key Answer Points: Prefer stateless callbacks and returned values; isolate per-invocation state; define synchronization if mutation is essential; test ordering and parallel behavior.
Common Mistakes: Assuming lambdas are automatically thread-safe.
Follow-Up Questions: How do collectors encapsulate accumulation?

## Functional Interfaces

### Q-JAVA8-FUNCTIONAL-001 - Functional Interface Definition
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What qualifies an interface as a functional interface?
Key Answer Points: It has one abstract method after excluding methods matching public `Object` methods; default and static methods are allowed; `@FunctionalInterface` enables compiler checking.
Common Mistakes: Counting default methods as abstract methods.
Follow-Up Questions: Name common `java.util.function` interfaces.

### Q-JAVA8-FUNCTIONAL-002 - Choosing a Standard Functional Type
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Choose among `Predicate`, `Function`, `Consumer`, and `Supplier` for testing, transforming, consuming, and providing values.
Key Answer Points: Predicate returns boolean; Function maps input to output; Consumer accepts input without a result; Supplier provides a value without input.
Common Mistakes: Choosing a type based only on its name without checking the signature.
Follow-Up Questions: What does `BiFunction` add?

### Q-JAVA8-FUNCTIONAL-003 - Public Callback API Design
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A library exposes several nearly identical callback interfaces with inconsistent checked-exception behavior. How would you consolidate or evolve them?
Key Answer Points: Reuse standard types when semantics match; retain custom interfaces for domain meaning or checked exceptions; document invocation, ordering, and thread behavior; migrate compatibly.
Common Mistakes: Forcing every callback into `Function` when it obscures the domain contract.
Follow-Up Questions: How can a custom functional interface improve diagnostics?

## Method References

### Q-JAVA8-METHODREF-001 - Method Reference Forms
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Name the common method-reference forms introduced with Java 8.
Key Answer Points: Static method, bound instance method, unbound instance method, and constructor references.
Common Mistakes: Assuming every lambda can be replaced with a clearer method reference.
Follow-Up Questions: What target type resolves an overloaded reference?

### Q-JAVA8-METHODREF-002 - Bound and Unbound References
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Explain the difference between `printer::print` and `Printer::print` when used as method references.
Key Answer Points: The first captures a receiver; the second uses a functional argument as the receiver when the signature matches.
Common Mistakes: Ignoring receiver evaluation timing and null behavior.
Follow-Up Questions: How does `Type::new` resolve constructor overloads?

### Q-JAVA8-METHODREF-003 - Readability Review
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A code review replaces every lambda with a method reference, but several references hide overload selection and side effects. What rule would you apply?
Key Answer Points: Prefer the form that makes behavior and types easiest to understand; extract named methods when behavior is nontrivial; preserve exception and receiver semantics.
Common Mistakes: Treating brevity as a readability metric.
Follow-Up Questions: When can an explicit lambda improve type inference?

## Collectors

### Q-JAVA8-COLLECTORS-001 - Collector Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is the role of a collector in a stream pipeline?
Key Answer Points: It describes mutable reduction through supplier, accumulator, combiner, and finisher behavior; standard collectors build common result containers.
Common Mistakes: Confusing an intermediate stream operation with a terminal collection.
Follow-Up Questions: What does `Collectors.toMap` require when keys collide?

### Q-JAVA8-COLLECTORS-002 - Grouping with Downstream Collectors
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How would you group orders by status and calculate the total amount per status?
Key Answer Points: Use `groupingBy` with a downstream `summing` collector; define currency/rounding and null-status policy; avoid materializing extra lists unnecessarily.
Common Mistakes: Grouping all records into lists and then repeatedly traversing them without need.
Follow-Up Questions: How can `mapping` compose with `groupingBy`?

### Q-JAVA8-COLLECTORS-003 - Parallel Reduction Correctness
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A custom collector works sequentially but gives incorrect results in parallel. What collector characteristics and combiner behavior would you inspect?
Key Answer Points: Ensure accumulator and combiner satisfy identity/associativity requirements; mark `CONCURRENT` or `UNORDERED` only when valid; test partitions and empty inputs.
Common Mistakes: Sharing one mutable container across tasks without a valid concurrent collector.
Follow-Up Questions: How does associativity enable parallel reduction?

## Date Time API

### Q-JAVA8-DATETIME-001 - Java 8 Date/Time Types
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Distinguish `LocalDate`, `LocalDateTime`, and `Instant`.
Key Answer Points: Local types have no zone/offset; `Instant` identifies a point on the UTC timeline; choose based on whether the domain describes wall time or a global instant.
Common Mistakes: Treating local date-time as a globally unambiguous timestamp.
Follow-Up Questions: When is `ZonedDateTime` needed?

### Q-JAVA8-DATETIME-002 - Daylight-Saving Transition
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can adding one day to a zoned local time differ from adding 24 hours to an instant?
Key Answer Points: Calendar-day arithmetic follows zone rules; elapsed-time arithmetic follows the timeline; daylight-saving transitions can create days with non-24-hour duration.
Common Mistakes: Applying a fixed offset for future local schedules.
Follow-Up Questions: How should an appointment store its intended zone?

### Q-JAVA8-DATETIME-003 - Time-Dependent Production Bug
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A billing job shifts by an hour for some customers after a regional time-rule update. How would you investigate and fix the time model?
Key Answer Points: Identify whether values represent instants, local schedules, or dates; use IANA zone IDs for regional rules; inspect stored offsets and tzdata; test transitions and define migration behavior.
Common Mistakes: Hard-coding offsets or using the server default zone.
Follow-Up Questions: How should recurring schedules handle nonexistent local times?

## Default and Static Interface Methods

### Q-JAVA8-DEFAULT-001 - Default Methods
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Why were default methods added to Java interfaces?
Key Answer Points: They enable interface evolution with reusable behavior while retaining compatibility for existing implementors when a meaningful default is possible.
Common Mistakes: Treating defaults as a replacement for all abstract class behavior.
Follow-Up Questions: How are conflicting defaults resolved?

### Q-JAVA8-DEFAULT-002 - Static Interface Methods
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How are static interface methods called, and are they inherited as instance methods by implementing classes?
Key Answer Points: Call them through the declaring interface; they are not instance methods inherited for overriding by implementors.
Common Mistakes: Invoking them polymorphically through an instance.
Follow-Up Questions: When should a helper be a static interface method versus a utility class method?

### Q-JAVA8-DEFAULT-003 - Interface Evolution
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A default method added to a public interface conflicts with methods from another interface in downstream classes. How should the API owner assess the release?
Key Answer Points: Check source compatibility across implementors; identify unrelated default conflicts; provide migration guidance or a more cohesive capability interface; test representative downstream implementations.
Common Mistakes: Assuming a default method is universally binary- and source-safe.
Follow-Up Questions: How does a superclass implementation affect conflict resolution?
