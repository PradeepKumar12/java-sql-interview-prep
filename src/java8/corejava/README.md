# Core Java

## Topic Overview

This folder contains Java 8 Core Java practice implementations that demonstrate object
construction, immutability, value semantics, inheritance behavior, enum modeling, and
thread-safe configuration publication. The current sources focus on implementation details
that are frequently tested in coding and design interviews.

## Concepts Covered

- Defensive copying and immutable snapshots
- `final` fields, `equals`, `hashCode`, and `toString`
- Static and instance initialization order
- Constructor chaining and virtual method dispatch
- `HashSet` behavior and normalized identity fields
- Enum fields, per-constant behavior, and state transitions
- Validation, lazy initialization, and safe publication
- Interface contracts, abstract classes, and runtime polymorphic dispatch
- Java serialization boundaries, transient derived state, and `readObject` validation
- Outer and non-static inner builders with detached immutable nested results
- Runtime annotations and reflection-based public-method dispatch

## Learning Objectives

- Implement immutable value objects without exposing mutable backing state.
- Trace class and instance initialization and avoid overridable calls during construction.
- Build consistent equality and hash-code implementations for immutable keys.
- Model a finite workflow with enums and enforce valid state transitions.
- Validate configuration before publication and preserve a single immutable snapshot.

## Interview Importance

Core Java object behavior is important in data-model, service, library, and framework
interviews. It tests whether candidates understand language semantics beyond syntax,
including aliasing, initialization hazards, set-key invariants, state invariants, and
concurrency-safe publication.

## Complexity Notes

- `P025_ImmutableAuditBundle.java`: O(n + m) for construction or mutable-payload copying,
  where `n` is metadata entries and `m` is payload bytes.
- `P026_InitializationDispatchTrace.java`: O(n) time and storage for `n` trace events.
- `P027_CustomerIdentityHashSet.java`: O(1) average time for `HashSet` add, lookup, and
  removal; O(n) storage for `n` identities.
- `P028_OrderStateMachine.java`: O(1) transition lookup and O(1) state storage in this fixed
  state model.
- `P029_ValidatedStaticConfiguration.java`: O(n) for validating and copying `n` settings
  during first initialization; O(1) average access after publication.
- `P030_PolymorphicPayrollModel.java`: O(n) time and O(1) auxiliary space for totaling
  `n` payable employees.
- `P120_ShipmentSnapshotSerialization.java`: O(n) time and space for construction and
  serialization of `n` status-history entries.
- `P121_NestedReportBuilder.java`: O(s + l) time and space to snapshot `s` sections and
  `l` total lines.
- `P220_AnnotatedCommandRegistry.java`: O(h + m) registration time for `h` handlers and
  `m` public methods; O(c) registry storage for `c` commands.

## Folder Structure

| File | Current topic |
| --- | --- |
| `P025_ImmutableAuditBundle.java` | Immutable audit snapshot with defensive copies |
| `P026_InitializationDispatchTrace.java` | Initialization order and constructor dispatch |
| `P027_CustomerIdentityHashSet.java` | Value equality and `HashSet` registry |
| `P028_OrderStateMachine.java` | Enum-based order transitions |
| `P029_ValidatedStaticConfiguration.java` | Validated lazy static configuration |
| `P030_PolymorphicPayrollModel.java` | Abstract payroll hierarchy and runtime polymorphism |
| `P120_ShipmentSnapshotSerialization.java` | Serializable snapshot, transient cache, and `readObject` validation |
| `P121_NestedReportBuilder.java` | Inner/outer nested builders and detached immutable reports |
| `P220_AnnotatedCommandRegistry.java` | Annotation discovery and reflection-based command invocation |

The corresponding coding questions P025-P030, P120-P121, and P220 are listed as
`Completed` in `docs/questions/core-java.md`.

## Related Topics

- `src/common/model/` and `src/common/data/` for shared domain data
- `src/java8/collections/` for collection contracts and usage
- `src/java8/optional/` for explicit optional values
- `src/java8/concurrency/` for broader synchronization and publication topics
- `src/java8/usingstream/` for transformations over Java collections

## Recommended Learning Order

1. Study immutable values and defensive copies with `P025`.
2. Trace hierarchy initialization and polymorphic dispatch with `P026`.
3. Learn normalized identity fields and the `equals`/`hashCode` contract with `P027`.
4. Model valid transitions and state-specific behavior with `P028`.
5. Combine validation, immutability, lazy publication, and concurrency with `P029`.
6. Practice abstract classes, interfaces, protected construction, and polymorphic payroll
   aggregation with `P030`.
7. Trace serialization boundaries and restore transient derived state with `P120`.
8. Compose an outer builder and non-static inner section builder with `P121`.
9. Discover runtime annotations and invoke public handlers safely with `P220`.
