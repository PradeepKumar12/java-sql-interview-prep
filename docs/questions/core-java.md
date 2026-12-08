# Core Java Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage. Output snippets are unverified until run by the Java coding agent.

## Inheritance

### Q-CORE-INHERITANCE-001 - Inheritance Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is inherited when a class extends another class, and which Java members are not directly inherited?
Key Answer Points: A subclass inherits accessible members; constructors are not inherited; private members are not directly accessible; Java classes have single class inheritance.
Common Mistakes: Saying private state does not exist in the object; assuming constructors are inherited.
Follow-Up Questions: How can a subclass initialize superclass state?

### Q-CORE-INHERITANCE-002 - Constructor Order in a Hierarchy
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What order is printed, and when does the superclass constructor run?
```java
class Parent { Parent() { System.out.print("P"); } }
class Child extends Parent { Child() { System.out.print("C"); } }
public class InitOrder {
    public static void main(String[] args) { new Child(); }
}
```
Output: not verified
Key Answer Points: The superclass constructor completes before the subclass constructor body.
Common Mistakes: Assuming the subclass constructor runs first.
Follow-Up Questions: How does an explicit `super(...)` call affect the order?

### Q-CORE-INHERITANCE-003 - Inheritance Versus Composition
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A subclass overrides many parent methods and is affected by unrelated parent changes. How would you decide whether to retain inheritance or refactor to composition?
Key Answer Points: Check substitutability and whether the relationship is truly “is-a”; identify fragile base-class coupling; composition can narrow exposed behavior and isolate changes; consider API compatibility and migration tests.
Common Mistakes: Applying inheritance only to reuse code; ignoring Liskov substitution.
Follow-Up Questions: When is a sealed hierarchy useful?

## Polymorphism

### Q-CORE-POLYMORPHISM-001 - Runtime Dispatch
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Explain runtime polymorphism in Java and how an overridden instance method is selected.
Key Answer Points: The reference type controls which members are accessible at compile time; the actual object type determines the overridden instance method at runtime.
Common Mistakes: Applying runtime dispatch to overloaded methods; confusing reference type with object type.
Follow-Up Questions: How do `static` methods differ?

### Q-CORE-POLYMORPHISM-002 - Overload and Override Selection
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What does this print, and which call is resolved at compile time?
```java
class Base { void show(Object x) { System.out.print("B"); } }
class Derived extends Base { void show(String x) { System.out.print("D"); } }
public class Dispatch {
    public static void main(String[] args) {
        Base value = new Derived();
        value.show("x");
    }
}
```
Output: not verified
Key Answer Points: The overload is selected using the declared type and argument at compile time; `show(Object)` is selected and then dispatched to the implementation that overrides that signature. `Derived` does not override it here.
Common Mistakes: Assuming overload resolution uses the runtime argument class.
Follow-Up Questions: What changes if `Derived` overrides `show(Object)`?

### Q-CORE-POLYMORPHISM-003 - Substitutability Failure
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A subtype passes unit tests but breaks callers by rejecting inputs accepted by its base type. How would you review the hierarchy?
Key Answer Points: Compare preconditions, postconditions, and invariants; preserve behavior expected through the base contract; prefer a separate abstraction or composition if behavior is not substitutable.
Common Mistakes: Treating method-signature compatibility as behavioral compatibility.
Follow-Up Questions: How do contract tests help protect substitutability?

## Encapsulation

### Q-CORE-ENCAPSULATION-001 - Encapsulation Purpose
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does encapsulation protect, and how do access modifiers help implement it?
Key Answer Points: Encapsulation hides implementation details and controls state changes through a deliberate API; access control and validation preserve invariants.
Common Mistakes: Equating encapsulation only with private fields and getters/setters.
Follow-Up Questions: When is an immutable class preferable?

### Q-CORE-ENCAPSULATION-002 - Mutable Collection Exposure
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: A class returns its internal mutable list from a getter. What bug can this permit, and how can the API prevent it?
Key Answer Points: Callers can mutate internal state without validation; expose an immutable view or defensive copy as required by the contract; consider nullability and nested mutable elements.
Common Mistakes: Assuming an unmodifiable wrapper makes the underlying list immutable if another reference can mutate it.
Follow-Up Questions: What is the difference between a defensive copy and an unmodifiable view?

### Q-CORE-ENCAPSULATION-003 - Preserving Domain Invariants
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A domain object has several public setters and can enter invalid states during concurrent updates. How would you redesign it while maintaining compatibility?
Key Answer Points: Identify invariants and update boundaries; introduce validated operations or immutable value objects; coordinate atomic multi-field changes; migrate callers and test invariants at API boundaries.
Common Mistakes: Adding validation independently to setters when a multi-field invariant can still be violated.
Follow-Up Questions: When should a domain object be immutable?

## Abstraction

### Q-CORE-ABSTRACTION-001 - Abstraction in Java
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Describe abstraction and distinguish it from encapsulation.
Key Answer Points: Abstraction exposes essential behavior while hiding unnecessary detail; encapsulation controls access to state and implementation.
Common Mistakes: Treating the terms as synonyms; assuming abstraction requires an abstract class.
Follow-Up Questions: How can an interface express an abstraction?

### Q-CORE-ABSTRACTION-002 - Leaky Abstraction
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: A storage interface exposes vendor-specific transaction handles to every caller. What makes this abstraction leaky, and what would you change?
Key Answer Points: Callers depend on implementation details; define the required capability at the interface boundary; isolate vendor-specific behavior in an adapter and preserve necessary transaction semantics.
Common Mistakes: Hiding every detail even when callers need a capability; leaking vendor types through method parameters.
Follow-Up Questions: What trade-offs arise when abstractions hide failure modes?

### Q-CORE-ABSTRACTION-003 - Choosing an Extension Boundary
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A platform has many implementations behind one interface, but every new feature adds methods all implementations cannot meaningfully support. How would you evolve the abstraction?
Key Answer Points: Reassess capability boundaries; split interfaces by cohesive behavior; use adapters or optional capabilities with explicit semantics; plan compatibility and tests for existing implementations.
Common Mistakes: Adding no-op methods that imply unsupported behavior.
Follow-Up Questions: When is interface segregation more useful than a common base type?

## Constructors

### Q-CORE-CONSTRUCTORS-001 - Constructor Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is a constructor, and what happens when a class declares no constructor?
Key Answer Points: Constructors initialize instances and have the class name with no return type; the compiler supplies a no-argument constructor only when no constructor is declared.
Common Mistakes: Writing a return type and turning it into a method; assuming a default constructor remains after adding a parameterized one.
Follow-Up Questions: How do constructor overloads work?

### Q-CORE-CONSTRUCTORS-002 - Constructor Chaining
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why must `this(...)` or `super(...)` appear first in a constructor, and how can chaining loops occur?
Key Answer Points: Constructor delegation must be the first statement; `this(...)` delegates within the class and `super(...)` invokes a superclass constructor; cyclic `this` delegation is invalid.
Common Mistakes: Placing statements before constructor delegation; confusing constructor chaining with ordinary method calls.
Follow-Up Questions: How are instance field initializers ordered relative to constructors?

### Q-CORE-CONSTRUCTORS-003 - Safe Construction and Escaping `this`
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A constructor registers `this` with a callback service before all fields are initialized. What failure can result, and how should construction be changed?
Key Answer Points: Other code can observe a partially initialized object; complete initialization before publication; use a factory or post-construction registration; validate final invariants before exposing the reference.
Common Mistakes: Publishing `this` from a constructor; assuming final fields solve early escape.
Follow-Up Questions: What safe-publication guarantees do final fields provide?

## Interfaces

### Q-CORE-INTERFACES-001 - Interface Contract
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does an interface define, and can a Java class implement more than one interface?
Key Answer Points: An interface declares a contract and may provide permitted default, static, or private methods depending on Java version; a class can implement multiple interfaces.
Common Mistakes: Claiming interfaces cannot contain implementation; confusing implementing an interface with extending a class.
Follow-Up Questions: Which Java version introduced default methods?

### Q-CORE-INTERFACES-002 - Conflicting Default Methods
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What must a class do if it implements two interfaces with the same unrelated default method signature?
Key Answer Points: The class must resolve the conflict by overriding the method; it can explicitly delegate with `InterfaceName.super.method()` where applicable.
Common Mistakes: Assuming one interface is chosen arbitrarily.
Follow-Up Questions: How does a superclass method interact with an interface default?

### Q-CORE-INTERFACES-003 - Evolving a Public Interface
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A library adds a new abstract method to a widely implemented public interface. How could this affect downstream consumers, and what compatibility strategy would you consider?
Key Answer Points: Existing implementations may fail compilation or linkage expectations; assess source and binary compatibility; consider a default method only if a safe semantic default exists, or introduce a capability interface and migration plan.
Common Mistakes: Adding a meaningless default implementation merely to preserve compilation.
Follow-Up Questions: How do interface versioning and semantic compatibility differ?

## Abstract Classes

### Q-CORE-ABSTRACT-001 - Abstract Class Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Can an abstract class be instantiated, and can it contain both abstract and concrete methods?
Key Answer Points: It cannot be instantiated directly; it can provide state, constructors, concrete methods, and abstract methods for subclasses to implement.
Common Mistakes: Assuming every method in an abstract class must be abstract.
Follow-Up Questions: Can an abstract class have a constructor?

### Q-CORE-ABSTRACT-002 - Abstract Class or Interface
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: When would shared state and protected implementation favor an abstract class over an interface?
Key Answer Points: Abstract classes can hold instance state and constructor-enforced invariants but consume the single class-inheritance slot; interfaces support multiple type contracts and looser coupling.
Common Mistakes: Choosing solely based on syntax or using inheritance for unrelated implementations.
Follow-Up Questions: Can a design use both?

### Q-CORE-ABSTRACT-003 - Fragile Base Class
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A base class calls an overridable method from its constructor, and subclasses behave differently depending on initialization order. How would you correct the design?
Key Answer Points: Avoid dispatching to overridable methods during construction; use private/final initialization steps or explicit post-construction hooks; keep invariants established before extension behavior runs.
Common Mistakes: Relying on subclass fields before their initializers execute.
Follow-Up Questions: How can composition remove the inheritance-order dependency?

## Access Modifiers

### Q-CORE-ACCESS-001 - Java Access Levels
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Compare `private`, package-private, `protected`, and `public` access.
Key Answer Points: `private` is class-scoped; package-private is same-package; `protected` permits same-package access and subclass access under Java rules; `public` is broadly accessible subject to module/export constraints.
Common Mistakes: Assuming `protected` means only subclasses; forgetting the default is package-private.
Follow-Up Questions: How do nested classes affect access?

### Q-CORE-ACCESS-002 - Protected Access Across Packages
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can a subclass in another package not use a protected member through every arbitrary superclass reference?
Key Answer Points: Cross-package protected access is constrained to subclass context and qualifying-reference rules; package-level access and subclass access are distinct.
Common Mistakes: Treating `protected` as public outside the package.
Follow-Up Questions: How can a small compile-time example clarify the rule?

### Q-CORE-ACCESS-003 - Public API Surface
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A library has exposed implementation classes and fields publicly for years. How would you reduce the API surface without breaking clients unexpectedly?
Key Answer Points: Inventory external usage; introduce stable interfaces/facades; deprecate before removal; preserve serialization and reflection contracts where relevant; use module exports deliberately and communicate migration paths.
Common Mistakes: Changing visibility in a patch without compatibility analysis.
Follow-Up Questions: What compatibility checks should run before a major release?

## Static

### Q-CORE-STATIC-001 - Static Members
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: How does a static field differ from an instance field?
Key Answer Points: A static field belongs to the class-level state and is shared by instances; an instance field belongs to each object.
Common Mistakes: Saying static means immutable; assuming static methods have a `this` reference.
Follow-Up Questions: When is a static utility method appropriate?

### Q-CORE-STATIC-002 - Field Hiding Versus Method Dispatch
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What does this print, and why is field access different from overridden method dispatch?
```java
class A { int value = 1; int get() { return value; } }
class B extends A { int value = 2; int get() { return value; } }
public class StaticDispatch {
    public static void main(String[] args) {
        A item = new B();
        System.out.println(item.value + ":" + item.get());
    }
}
```
Output: not verified
Key Answer Points: Fields are selected using the reference's declared type; instance methods dispatch using the runtime class.
Common Mistakes: Treating field hiding as overriding.
Follow-Up Questions: What happens when static methods are hidden?

### Q-CORE-STATIC-003 - Static Mutable State
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A static cache is shared across requests and grows without bound. What risks do you assess, and how would you change ownership and lifecycle?
Key Answer Points: Check thread safety, memory retention, tenant isolation, invalidation, and lifecycle; use a bounded cache or dependency-managed component with explicit policy and metrics.
Common Mistakes: Replacing it with another unbounded global map; assuming synchronization prevents memory leaks.
Follow-Up Questions: When is a class-initialization singleton appropriate?

## Final

### Q-CORE-FINAL-001 - Uses of `final`
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What can `final` mean for a variable, method, and class?
Key Answer Points: A final variable is assigned once; a final method cannot be overridden; a final class cannot be subclassed. A final reference does not make its referenced object immutable.
Common Mistakes: Equating final references with immutable objects.
Follow-Up Questions: What is a blank final field?

### Q-CORE-FINAL-002 - Final Reference to a Mutable Object
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Can a `final List<String>` still have elements added? Explain what is fixed.
Key Answer Points: The reference cannot be reassigned after initialization, but the list object can remain mutable; immutability requires controlling the object's state and aliases.
Common Mistakes: Assuming `final` freezes the object.
Follow-Up Questions: How can an immutable list be exposed safely in Java 8?

### Q-CORE-FINAL-003 - Final Fields and Safe Publication
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: How do final fields help immutable objects, and why do they not make unsafe publication or mutable referenced objects universally safe?
Key Answer Points: Properly initialized final fields receive special initialization guarantees; constructor escape still matters, and referenced mutable state can change independently; publish objects through safe mechanisms.
Common Mistakes: Treating `final` as a replacement for synchronization for all state.
Follow-Up Questions: What does defensive copying add?

## String Pool and Immutability

### Q-CORE-STRINGPOOL-001 - String Pool Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is the string pool, and how can `equals` and `==` differ for strings?
Key Answer Points: The pool reuses canonical string instances; `equals` compares contents while `==` compares references; correctness should generally use content equality.
Common Mistakes: Depending on literal interning for value comparison.
Follow-Up Questions: What does `intern()` do?

### Q-CORE-STRINGPOOL-002 - Literal, Constructor, and `intern`
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What does this print? Explain the references involved.
```java
public class PoolCheck {
    public static void main(String[] args) {
        String a = "api";
        String b = new String("api");
        String c = b.intern();
        System.out.println((a == b) + ":" + (a == c));
    }
}
```
Output: not verified
Key Answer Points: The constructor creates a distinct object; `intern()` returns the canonical pooled reference for the same contents.
Common Mistakes: Assuming `new String` is pooled as the same object.
Follow-Up Questions: What memory or performance considerations apply to interning dynamic input?

### Q-CORE-STRINGPOOL-003 - String Immutability in a Security Boundary
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: Why is string immutability useful for sharing and security-sensitive values, and why is `String` still not ideal for every secret?
Key Answer Points: Immutability supports safe sharing and stable hash behavior; strings cannot be reliably cleared and copies may persist; mutable character storage can allow controlled clearing but has its own lifecycle risks.
Common Mistakes: Claiming a secret string can be securely erased by setting its variable to null.
Follow-Up Questions: How do logging and heap dumps affect secret exposure?

## `equals` and `hashCode`

### Q-CORE-EQUALS-001 - Equality Contract
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: State the main `equals` contract properties and the relationship to `hashCode`.
Key Answer Points: Equality is reflexive, symmetric, transitive, consistent, and false for null; equal objects must have equal hash codes, but equal hash codes do not prove equality.
Common Mistakes: Implementing `equals` without `hashCode`; assuming hash codes are unique.
Follow-Up Questions: Which fields should participate in equality?

### Q-CORE-EQUALS-002 - Mutable Hash Key
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What can happen when a key's equality fields change after insertion into a `HashMap`?
Key Answer Points: Its hash bucket may no longer correspond to its new hash, making lookup/removal unreliable; keys should be immutable in equality-relevant state while stored.
Common Mistakes: Blaming the map for violating its contract.
Follow-Up Questions: How does resizing affect stored keys?

### Q-CORE-EQUALS-003 - Equality Across Inheritance
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A base class and subclass add different equality fields, causing symmetry or transitivity failures. What designs avoid this trap?
Key Answer Points: Avoid value equality across open inheritance hierarchies unless the contract is sound; use composition, final value classes, or a carefully defined `canEqual` pattern where justified; test contract properties.
Common Mistakes: Using `instanceof` casually while comparing subclass state.
Follow-Up Questions: How do records define equality?

## Wrapper Classes

### Q-CORE-WRAPPER-001 - Primitive Wrappers
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Why are wrapper classes needed, and how do they differ from primitives?
Key Answer Points: Wrappers are objects usable in generics and nullable APIs; primitives hold values directly; boxing/unboxing converts between them.
Common Mistakes: Assuming wrappers have identical performance or null behavior to primitives.
Follow-Up Questions: What is autoboxing?

### Q-CORE-WRAPPER-002 - Wrapper Identity and Unboxing
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why is `Integer` comparison with `==` unsafe for numeric equality, and what risk occurs when unboxing null?
Key Answer Points: `==` compares references for wrappers; caching can make some identities appear equal but is not a value-equality contract; unboxing null throws `NullPointerException`.
Common Mistakes: Depending on wrapper caching boundaries.
Follow-Up Questions: Which comparison should be used for nullable wrappers?

### Q-CORE-WRAPPER-003 - Boxing in a Hot Path
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A numeric aggregation allocates heavily after a refactor to generic collections. How would you verify whether boxing contributes and address it safely?
Key Answer Points: Profile allocations and CPU; inspect generic collection boundaries and unboxing; consider primitive arrays or specialized structures when measured; preserve null and overflow semantics.
Common Mistakes: Optimizing based on assumptions; replacing clear APIs with custom primitive containers without evidence.
Follow-Up Questions: How can JMH avoid misleading microbenchmarks?

## Enums

### Q-CORE-ENUM-001 - Enum Benefits
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Why use an enum instead of a set of integer constants?
Key Answer Points: Enums provide a type-safe finite set, readable names, and support fields and methods; they prevent many invalid values at compile time.
Common Mistakes: Persisting ordinal values as stable identifiers.
Follow-Up Questions: How can an enum hold per-constant behavior?

### Q-CORE-ENUM-002 - Enum Ordinal Persistence
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why is persisting `ordinal()` risky when enum constants may be reordered?
Key Answer Points: Ordinals are declaration positions and can change; persist an explicit stable code or name with a migration policy.
Common Mistakes: Treating enum declaration order as a permanent external contract.
Follow-Up Questions: How should unknown persisted enum codes be handled?

### Q-CORE-ENUM-003 - Extensible State Modeling
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A workflow's status list changes frequently and new statuses are configured per tenant. Should it remain an enum?
Key Answer Points: Enums fit a compile-time finite domain; tenant-configured or dynamic values may need a validated value object or database-backed registry; consider exhaustiveness and compatibility.
Common Mistakes: Forcing dynamic business configuration into code deployments.
Follow-Up Questions: How can a value object preserve type safety?

## Inner Classes

### Q-CORE-INNER-001 - Nested Class Types
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Distinguish a static nested class from a non-static inner class.
Key Answer Points: A non-static inner class has an enclosing-instance association; a static nested class does not require an outer instance.
Common Mistakes: Calling every nested class an inner class; assuming static nested classes cannot access private outer members.
Follow-Up Questions: How is a non-static inner class instantiated?

### Q-CORE-INNER-002 - Captured Outer Reference
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How can a non-static inner object unintentionally keep a large outer object alive?
Key Answer Points: The inner instance retains its enclosing instance; a long-lived callback or listener can therefore retain the outer object; use a static nested class or explicit weak/cleanup strategy when appropriate.
Common Mistakes: Assuming an inner class has no hidden reference to its enclosing object.
Follow-Up Questions: How do lambdas differ in `this` binding?

### Q-CORE-INNER-003 - Callback Lifecycle Leak
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A UI component registers an anonymous inner-class listener with a long-lived service and is never collected. How would you diagnose and fix the lifecycle leak?
Key Answer Points: Inspect heap-retainer paths; unregister listeners on lifecycle end; avoid capturing unnecessary outer state; use static nested callback holders only when semantics allow.
Common Mistakes: Replacing strong references with weak references without defining cleanup guarantees.
Follow-Up Questions: What tests can verify listener removal?

## Serialization

### Q-CORE-SERIALIZATION-001 - Java Serialization Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does `Serializable` indicate, and what is `serialVersionUID` used for?
Key Answer Points: It is a marker interface for Java object serialization; the UID helps identify compatible class versions during deserialization.
Common Mistakes: Treating Java serialization as automatically safe for untrusted input.
Follow-Up Questions: What does `transient` do?

### Q-CORE-SERIALIZATION-002 - `transient` and Deserialization
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What happens to a transient field after default deserialization, and how can invariants be restored?
Key Answer Points: It is not included in default field serialization and receives a default value; custom serialization hooks or post-load validation may be needed.
Common Mistakes: Assuming constructors of serializable classes always initialize fields during deserialization.
Follow-Up Questions: How do `readObject` and `writeObject` work?

### Q-CORE-SERIALIZATION-003 - Deserializing Untrusted Data
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A service accepts serialized Java objects from external clients. What security and compatibility risks require a redesign?
Key Answer Points: Native deserialization can instantiate dangerous object graphs; prefer constrained data formats and explicit schemas; if unavoidable, use strict filters, validation, size/depth limits, and versioning.
Common Mistakes: Relying on authentication alone to make arbitrary object deserialization safe.
Follow-Up Questions: What does an `ObjectInputFilter` restrict?

## Annotations

### Q-CORE-ANNOTATIONS-001 - Annotation Purpose
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What information can annotations provide, and do annotations execute behavior by themselves?
Key Answer Points: Annotations attach metadata for compiler, tools, or runtime consumers; a framework or reflection-based code must interpret them.
Common Mistakes: Assuming adding an annotation automatically changes runtime behavior.
Follow-Up Questions: What is a retention policy?

### Q-CORE-ANNOTATIONS-002 - Retention and Target
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How do `RetentionPolicy.SOURCE`, `CLASS`, and `RUNTIME` affect annotation availability?
Key Answer Points: SOURCE is discarded by the compiler; CLASS is recorded in class files but not necessarily runtime-reflectable; RUNTIME remains available at runtime; `@Target` restricts legal locations.
Common Mistakes: Expecting a SOURCE annotation to be visible through reflection.
Follow-Up Questions: When is an annotation processor useful?

### Q-CORE-ANNOTATIONS-003 - Annotation-Driven Configuration
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A framework scans thousands of classes at startup and annotation changes cause unexpected behavior. How would you make discovery reliable and observable?
Key Answer Points: Define retention and inheritance semantics; validate annotation combinations; cache metadata safely; report conflicts clearly; test generated and runtime-discovered metadata across class loaders.
Common Mistakes: Assuming annotations are inherited uniformly across all element types.
Follow-Up Questions: When should configuration move to explicit registration?

## Reflection

### Q-CORE-REFLECTION-001 - Reflection Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What can reflection inspect at runtime, and what does `Class` represent?
Key Answer Points: Reflection can inspect classes, members, annotations, and constructors subject to access/module rules; `Class` describes a loaded type.
Common Mistakes: Assuming reflection bypasses all access checks in every Java version.
Follow-Up Questions: How can a class be loaded by name?

### Q-CORE-REFLECTION-002 - Reflective Access and Modules
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can reflective access to a private member fail even after `setAccessible(true)` in modular Java?
Key Answer Points: Strong encapsulation and module boundaries can prevent deep reflection unless the package is appropriately opened; access depends on runtime/module configuration and security context.
Common Mistakes: Assuming `setAccessible` always succeeds.
Follow-Up Questions: What is the difference between exporting and opening a package?

### Q-CORE-REFLECTION-003 - Reflection in a Hot Path
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A request path repeatedly discovers fields and invokes methods reflectively. How would you decide whether to retain reflection or replace/cache it?
Key Answer Points: Profile first; cache immutable metadata or method handles where appropriate; consider startup scanning, access failures, native-image constraints, and maintainability; keep invocation errors explicit.
Common Mistakes: Claiming reflection is always prohibitively slow or assuming caching removes all costs.
Follow-Up Questions: When can method handles provide a better fit?
