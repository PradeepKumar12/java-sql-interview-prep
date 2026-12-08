# Design Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage.

## SOLID

### Q-DESIGN-SOLID-001 - SOLID Overview
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Name the SOLID principles and briefly state what design pressure each addresses.
Key Answer Points: Single responsibility, open/closed, Liskov substitution, interface segregation, dependency inversion; each supports cohesion, extension, substitutability, focused contracts, or decoupling.
Common Mistakes: Treating each principle as an absolute rule independent of context.
Follow-Up Questions: Which principle is most relevant to a class with many unrelated reasons to change?

### Q-DESIGN-SOLID-002 - Applying Interface Segregation
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: A worker interface forces read-only clients to implement write methods. How would you redesign it?
Key Answer Points: Split cohesive capabilities into smaller interfaces; clients depend only on operations they use; adapt existing implementations while preserving compatibility.
Common Mistakes: Splitting every method into a separate interface without cohesive boundaries.
Follow-Up Questions: How does dependency inversion complement this change?

### Q-DESIGN-SOLID-003 - SOLID Trade-Off Review
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A codebase has many tiny abstractions added in the name of SOLID, making simple changes difficult. How would you decide what to consolidate?
Key Answer Points: Evaluate volatility, cohesion, testability, and real extension needs; remove indirection without stable value; preserve boundaries that isolate meaningful change.
Common Mistakes: Measuring design quality by interface count.
Follow-Up Questions: How can change history reveal useful boundaries?

## Factory Pattern

### Q-DESIGN-FACTORY-001 - Factory Intent
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What problem does a factory help solve?
Key Answer Points: It centralizes or abstracts object creation when construction varies or callers should depend on an abstraction rather than concrete types.
Common Mistakes: Adding a factory for a single trivial constructor with no variation.
Follow-Up Questions: How does a factory method differ from an abstract factory?

### Q-DESIGN-FACTORY-002 - Extensible Factory
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: A switch statement creates a new handler for every payment type. How could a registry or factory improve extension and validation?
Key Answer Points: Map stable type identifiers to creators; validate duplicate/unknown registrations; keep creation dependencies explicit and test each implementation.
Common Mistakes: Replacing a clear switch with reflection and string-based magic without need.
Follow-Up Questions: How can dependency injection supply implementations?

### Q-DESIGN-FACTORY-003 - Factory Registry Lifecycle
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A plugin-based factory registry changes at runtime while requests create objects. What consistency and lifecycle rules must be defined?
Key Answer Points: Define atomic registration snapshots, duplicate policy, thread safety, plugin unloading, error behavior, and whether created instances are shared or per-call.
Common Mistakes: Exposing a mutable global registry without synchronization or ownership.
Follow-Up Questions: How would you make reloads atomic?

## Singleton Pattern

### Q-DESIGN-SINGLETON-001 - Singleton Intent
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does the Singleton pattern guarantee within its intended scope?
Key Answer Points: A controlled single instance and access point within a class-loader/process context; it does not automatically imply cluster-wide uniqueness.
Common Mistakes: Assuming a singleton is unique across JVMs.
Follow-Up Questions: How can an enum implement a JVM singleton?

### Q-DESIGN-SINGLETON-002 - Singleton Initialization
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Compare eager initialization, the initialization-on-demand holder, and double-checked locking.
Key Answer Points: Eager is simple but always initializes; holder idiom uses class initialization lazily; double-checked locking needs volatile and careful implementation.
Common Mistakes: Omitting volatile or adding unnecessary synchronization to a simple holder.
Follow-Up Questions: How do tests isolate singleton state?

### Q-DESIGN-SINGLETON-003 - Global State Refactor
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A singleton client holds mutable configuration and makes tests order-dependent. How would you reduce global coupling?
Key Answer Points: Inject a scoped dependency; make configuration immutable or explicitly reloadable; define lifecycle and ownership; migrate callers and isolate tests.
Common Mistakes: Replacing one singleton with another service locator.
Follow-Up Questions: When is a process-wide singleton still justified?

## Builder Pattern

### Q-DESIGN-BUILDER-001 - Builder Use Case
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: When can a builder improve construction of an object with many optional parameters?
Key Answer Points: Named chained methods improve readability and reduce telescoping constructors; builder validates required fields before build.
Common Mistakes: Using a mutable builder as the final domain object.
Follow-Up Questions: How can a builder support immutable results?

### Q-DESIGN-BUILDER-002 - Builder Validation
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Where should cross-field invariants be validated when using a builder?
Key Answer Points: Validate at `build()` before creating the object; setters can validate local constraints, but complete invariants may depend on several values.
Common Mistakes: Producing invalid partially configured objects.
Follow-Up Questions: How can staged builders enforce required calls at compile time?

### Q-DESIGN-BUILDER-003 - Builder API Compatibility
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A public builder has hundreds of options and duplicate sources of truth. How would you simplify it without destabilizing clients?
Key Answer Points: Group cohesive configuration; deprecate aliases; define defaults centrally; preserve validation and binary/source compatibility; migrate by usage evidence.
Common Mistakes: Removing builder methods without a transition plan.
Follow-Up Questions: When should configuration be represented as separate value objects?

## Strategy Pattern

### P024 - Implement Pricing Strategies
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/designpatterns/P024_PricingStrategies.java`
Problem Statement: Model regular, member, and seasonal pricing as interchangeable strategies and calculate a final price from a base amount. Keep strategy selection separate from price calculation.
Sample Input and Expected Output: Base price 100 with a 10% member discount -> 90, using the specified currency/rounding rule.
Edge Cases: Null strategy; negative base amount; zero; percentage boundaries; currency rounding.
Expected Concepts: Strategy pattern, interface, composition, validation.
Expected Time / Space Complexity: O(1) calculation and O(1) additional space.
Follow-Up Questions: How should strategies receive customer or promotion context without excessive parameters?

### Q-DESIGN-STRATEGY-002 - Strategy Selection
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How can a service choose a strategy by business context while keeping selection testable?
Key Answer Points: Resolve a validated strategy through explicit registry/factory or dependency injection; keep strategy logic independent; define behavior for unknown contexts.
Common Mistakes: Scattering type conditionals across callers.
Follow-Up Questions: How can strategies be composed?

### Q-DESIGN-STRATEGY-003 - Strategy Proliferation
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A pricing system has dozens of strategies with overlapping rules and precedence conflicts. How would you model composition and precedence?
Key Answer Points: Make rule ordering explicit; separate policy data from algorithms where appropriate; define conflict resolution and explainability; test combinations and effective dates.
Common Mistakes: Encoding precedence in class names or registration order accidentally.
Follow-Up Questions: When is a rules engine warranted?

## Observer Pattern

### Q-DESIGN-OBSERVER-001 - Observer Intent
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Describe the subject-observer relationship.
Key Answer Points: A subject notifies registered observers of events or state changes; it reduces direct coupling but introduces lifecycle and delivery concerns.
Common Mistakes: Assuming notification implies reliable durable delivery.
Follow-Up Questions: How does publish-subscribe differ?

### Q-DESIGN-OBSERVER-002 - Listener Lifecycle
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What memory leak can occur when observers are registered but never removed?
Key Answer Points: The subject retains listeners and their captured objects; provide explicit unregistration or scoped subscriptions and test cleanup.
Common Mistakes: Using weak references as the only lifecycle design.
Follow-Up Questions: How should observer exceptions be handled?

### Q-DESIGN-OBSERVER-003 - Reliable Event Delivery
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A business event must survive process failure, but the current in-memory observer notification can be lost. How would you evolve delivery?
Key Answer Points: Separate in-process notifications from durable integration events; use an outbox or durable broker flow; define ordering, retry, idempotency, and dead-letter behavior.
Common Mistakes: Treating synchronous observer callbacks as durable messaging.
Follow-Up Questions: How can the outbox avoid a database/broker dual-write gap?

## Adapter Pattern

### Q-DESIGN-ADAPTER-001 - Adapter Intent
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does an adapter do?
Key Answer Points: It translates one interface or data contract into another so incompatible components can collaborate.
Common Mistakes: Confusing adapter with decorator, which adds behavior while preserving an interface.
Follow-Up Questions: What is an object adapter?

### Q-DESIGN-ADAPTER-002 - Third-Party API Adapter
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: A vendor SDK returns vendor-specific exceptions and models. What should an adapter expose to the domain layer?
Key Answer Points: Translate models and errors into stable domain contracts; isolate vendor dependencies; preserve meaningful error categories and observability.
Common Mistakes: Leaking SDK types through every service boundary.
Follow-Up Questions: How would an anti-corruption layer expand this idea?

### Q-DESIGN-ADAPTER-003 - Vendor Migration
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: Two payment providers must operate during a gradual migration. How would adapters support safe routing and comparison?
Key Answer Points: Define common capabilities and provider-specific limits; route explicitly; preserve idempotency and reconciliation; compare results without double-charging; enable staged rollback.
Common Mistakes: Forcing provider-specific semantics into a false lowest-common-denominator API.
Follow-Up Questions: How would you test contract parity?

## Decorator Pattern

### Q-DESIGN-DECORATOR-001 - Decorator Intent
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: How does a decorator add behavior while preserving an object's interface?
Key Answer Points: It wraps a component implementing the same abstraction and delegates while adding focused behavior.
Common Mistakes: Confusing decoration with subclass-only inheritance.
Follow-Up Questions: How do Java I/O streams use decorators?

### Q-DESIGN-DECORATOR-002 - Decorator Ordering
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can ordering of logging, caching, retry, and metrics decorators change behavior?
Key Answer Points: Wrapping order changes which calls are observed, cached, retried, or timed; define and test composition order explicitly.
Common Mistakes: Assuming decorators commute.
Follow-Up Questions: How should exceptions pass through wrappers?

### Q-DESIGN-DECORATOR-003 - Wrapper Chain Diagnosis
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A deep decorator chain causes duplicate retries and misleading latency metrics. How would you make the chain understandable and safe?
Key Answer Points: Map ownership and order; centralize composition; define retry boundaries and metric semantics; expose component names in traces; test failure propagation.
Common Mistakes: Adding retries at multiple layers without a shared budget.
Follow-Up Questions: When is explicit pipeline configuration clearer than nested wrappers?

## Low-Level Design

### Q-DESIGN-LLD-001 - LLD Approach
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What steps would you take to design a small object-oriented feature from a requirement?
Key Answer Points: Clarify use cases and constraints; identify entities and responsibilities; define APIs and invariants; model interactions; consider errors and testability.
Common Mistakes: Starting with classes before clarifying behavior.
Follow-Up Questions: How do sequence diagrams help?

### Q-DESIGN-LLD-002 - Model a Parking Lot
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Design the core objects and operations for a parking lot with multiple vehicle and spot types.
Key Answer Points: Define allocation policy, spot compatibility, ticket lifecycle, pricing, availability, and concurrency; isolate policies behind abstractions; persist state if required.
Common Mistakes: Encoding all behavior in one manager class.
Follow-Up Questions: How would concurrent entry gates avoid double allocation?

### Q-DESIGN-LLD-003 - Evolving a Domain Model
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A well-factored LLD becomes difficult to extend for regional rules and audit requirements. How do you evolve it without over-generalizing?
Key Answer Points: Trace variation points to actual requirements; isolate policy and persistence boundaries; maintain invariants and audit events; migrate incrementally with characterization tests.
Common Mistakes: Adding generic extension hooks without a known use case.
Follow-Up Questions: How can domain events support auditability?

## High-Level Design

### Q-DESIGN-HLD-001 - HLD Fundamentals
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What are the main artifacts of a high-level system design?
Key Answer Points: Requirements and scale assumptions, components, data flows, interfaces, storage, reliability, security, and major trade-offs.
Common Mistakes: Drawing boxes without defining load or consistency requirements.
Follow-Up Questions: What non-functional requirements should be clarified first?

### Q-DESIGN-HLD-002 - Capacity Estimate
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How would you estimate storage and request volume for a service before selecting components?
Key Answer Points: State assumptions; estimate users, request rates, payload sizes, retention, replication, and peak factors; show orders of magnitude and validate with metrics.
Common Mistakes: Presenting precise-looking estimates without assumptions.
Follow-Up Questions: How does read/write ratio affect architecture?

### Q-DESIGN-HLD-003 - Architecture Trade-Off
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A design review proposes a distributed cache and several services for a modest workload. How would you assess whether that complexity is justified?
Key Answer Points: Compare requirements, failure modes, operational burden, latency, team capacity, and simpler baselines; define measurable decision criteria and migration triggers.
Common Mistakes: Choosing fashionable technologies instead of requirement-driven components.
Follow-Up Questions: How can an architecture record preserve rationale?

## System Design

### Q-DESIGN-SYSTEM-001 - System Design Requirements
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is the difference between functional and non-functional requirements in a system design?
Key Answer Points: Functional requirements state behavior; non-functional requirements constrain quality such as latency, availability, security, and scale.
Common Mistakes: Treating scale as the only non-functional requirement.
Follow-Up Questions: How do SLIs and SLOs make requirements measurable?

### Q-DESIGN-SYSTEM-002 - Design a Rate Limiter
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Design a rate limiter for an API. Compare fixed window, sliding window, and token bucket approaches.
Key Answer Points: Define key, limit, burst behavior, clock, and distribution; token bucket allows bounded bursts; choose storage/atomicity based on single-node or distributed needs.
Common Mistakes: Ignoring clock boundaries, hot keys, and failure policy.
Follow-Up Questions: What should happen if the limiter store is unavailable?

### Q-DESIGN-SYSTEM-003 - Multi-Region Reliability
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A global service needs low latency and strong correctness for writes. How would you expose the consistency and availability trade-offs and propose a migration path?
Key Answer Points: Clarify invariants and acceptable staleness; compare single-writer, regional ownership, and consensus approaches; quantify latency/failure domains; plan conflict handling, observability, and staged rollout.
Common Mistakes: Claiming global strong consistency without accounting for network partitions and latency.
Follow-Up Questions: How should disaster recovery objectives shape replication?
