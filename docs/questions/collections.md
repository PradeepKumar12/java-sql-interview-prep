# Collections Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage. Output snippets are unverified until run by the Java coding agent.

## List

### Q-COL-LIST-001 - List Contract
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What guarantees does `List` provide that distinguish it from `Set`?
Key Answer Points: A list is an ordered sequence, supports positional access, and may allow duplicates; implementations can differ in mutability and performance.
Common Mistakes: Assuming every list is mutable or every list has constant-time indexed access.
Follow-Up Questions: Which interface is suited to unique membership?

### Q-COL-LIST-002 - `subList` View
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Is `list.subList(from, to)` an independent copy? What can happen if either view or backing list is structurally modified?
Key Answer Points: It is a backed view; changes may reflect through both references, and unrelated structural modification can invalidate the view.
Common Mistakes: Treating the returned range as an independent snapshot.
Follow-Up Questions: How can a copy be made?

### Q-COL-LIST-003 - Choosing List Semantics
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: An API returns a list that callers may retain while the service updates its backing data. How will you define snapshot, live-view, and mutation semantics?
Key Answer Points: Specify ownership and consistency guarantees; choose defensive copies, immutable snapshots, or a synchronized live view deliberately; account for allocation and concurrent modification.
Common Mistakes: Leaving aliasing behavior undocumented.
Follow-Up Questions: How should pagination work over a changing list?

## ArrayList

### Q-COL-ARRAYLIST-001 - ArrayList Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What internal structure does `ArrayList` use, and what are typical costs for append and indexed lookup?
Key Answer Points: It uses a resizable array; indexed access is O(1), append is amortized O(1), and middle insertion/removal shifts elements.
Common Mistakes: Claiming each append is guaranteed O(1) worst case.
Follow-Up Questions: When can an initial capacity help?

### Q-COL-ARRAYLIST-002 - Structural Modification During Iteration
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can removing an element from an `ArrayList` inside an enhanced for-loop throw `ConcurrentModificationException`, even on one thread?
Key Answer Points: The iterator detects unexpected structural changes; single-threaded mutation can violate iterator expectations just like cross-thread mutation.
Common Mistakes: Assuming the exception proves multiple threads are involved.
Follow-Up Questions: Which iterator method safely removes the current element?

### Q-COL-ARRAYLIST-003 - ArrayList Growth Pressure
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A batch job appends millions of known-count records and causes allocation spikes. How would you assess pre-sizing or an alternative representation?
Key Answer Points: Measure allocation and copy costs; pre-size when count estimates are reliable; consider memory footprint, clear/reuse behavior, and whether streaming avoids materialization.
Common Mistakes: Reserving an excessively large capacity without measuring memory impact.
Follow-Up Questions: How does capacity differ from size?

## LinkedList

### Q-COL-LINKEDLIST-001 - LinkedList Structure
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What are the main structural and access characteristics of Java's `LinkedList`?
Key Answer Points: It is a doubly linked list implementing `List` and `Deque`; indexed access requires traversal; it has per-node object/link overhead.
Common Mistakes: Assuming indexed access is O(1) because it implements `List`.
Follow-Up Questions: When might `ArrayDeque` be better?

### Q-COL-LINKEDLIST-002 - Iterator Versus Repeated Indexing
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can a loop that repeatedly calls `get(i)` on a `LinkedList` become quadratic?
Key Answer Points: Each indexed lookup may traverse from an end; repeated lookups can sum to O(n²); use an iterator for sequential traversal.
Common Mistakes: Applying `ArrayList` complexity assumptions to every `List`.
Follow-Up Questions: What is the corresponding traversal cost in `ArrayList`?

### Q-COL-LINKEDLIST-003 - LinkedList in a Latency-Sensitive Path
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A team chose `LinkedList` to avoid array copying, but cache misses and allocation dominate latency. How would you evaluate alternatives?
Key Answer Points: Profile representative operations; account for node allocation and locality; compare `ArrayList`, `ArrayDeque`, or a specialized structure against actual insertion/removal patterns.
Common Mistakes: Selecting by asymptotic insertion complexity without considering traversal and locality.
Follow-Up Questions: How does access through an iterator affect insertion complexity?

## Set

### Q-COL-SET-001 - Set Semantics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does a `Set` guarantee, and how is element uniqueness determined?
Key Answer Points: A set excludes duplicate elements according to its equality semantics; iteration order depends on implementation.
Common Mistakes: Assuming a set is always sorted or insertion-ordered.
Follow-Up Questions: Which set preserves insertion order?

### Q-COL-SET-002 - Equality and Duplicate Detection
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What must a custom element implement correctly to behave predictably in a hash-based set?
Key Answer Points: Consistent `equals` and `hashCode`; equal objects must have equal hashes; equality-relevant state should not change while stored.
Common Mistakes: Overriding only one method or mutating key fields after insertion.
Follow-Up Questions: How does `TreeSet` determine uniqueness?

### Q-COL-SET-003 - Set Choice for Deterministic APIs
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A service's response order changes across runs because it serializes a `HashSet`. How would you make output deterministic without changing uniqueness semantics?
Key Answer Points: Choose an explicit order, such as sorted output or insertion-order preservation; do not rely on hash iteration; document ordering and assess comparator consistency.
Common Mistakes: Treating a stable observed hash order as a contract.
Follow-Up Questions: What is the cost of sorting before serialization?

## Queue

### Q-COL-QUEUE-001 - Queue Interface Operations
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Contrast `add`/`remove`/`element` with `offer`/`poll`/`peek`.
Key Answer Points: The first group generally reports operation failure by exception; the second uses special return values; both expose FIFO-oriented operations, subject to implementation.
Common Mistakes: Confusing `peek` with removal.
Follow-Up Questions: Which return values require care when null elements are allowed?

### Q-COL-QUEUE-002 - Bounded Blocking Queue
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: When would `put`/`take` on a bounded blocking queue be preferable to polling a regular queue?
Key Answer Points: Blocking operations provide coordination and backpressure; capacity bounds memory; interruption and shutdown behavior need handling.
Common Mistakes: Busy-waiting on an empty queue or ignoring interruption.
Follow-Up Questions: How can a poison-pill shutdown protocol fail?

### Q-COL-QUEUE-003 - Queue Saturation Policy
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A worker queue reaches capacity during bursts. Define a policy that preserves system stability and makes lost or delayed work observable.
Key Answer Points: Select block/reject/drop/persist behavior per workload; expose depth, age, rejection, and processing metrics; coordinate retries and downstream capacity; define shutdown and fairness.
Common Mistakes: Increasing capacity indefinitely; silently discarding tasks.
Follow-Up Questions: How should queue capacity relate to latency objectives?

## PriorityQueue

### Q-COL-PRIORITYQUEUE-001 - PriorityQueue Ordering
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What ordering does a natural-order `PriorityQueue` expose at its head?
Key Answer Points: The least element is at the head; repeated `poll` retrieves priorities in order; iteration is not guaranteed to be sorted.
Common Mistakes: Treating its internal heap array as a sorted list.
Follow-Up Questions: How is a max-priority queue defined?

### Q-COL-PRIORITYQUEUE-002 - Comparator for PriorityQueue
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why should a comparator avoid subtraction such as `a.priority - b.priority`?
Key Answer Points: Subtraction can overflow and violate comparator ordering; use `Comparator.comparingInt` or comparison methods.
Common Mistakes: Returning arbitrary nonzero values without antisymmetry/transitivity.
Follow-Up Questions: How should ties be broken deterministically?

### Q-COL-PRIORITYQUEUE-003 - Mutable Priorities
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A task's priority field changes after insertion, but the queue still returns it in its old position. How would you fix the scheduling model?
Key Answer Points: Heap order is not automatically repaired after key mutation; remove/reinsert or use immutable priority entries with versioning; consider stale-entry cleanup and concurrency.
Common Mistakes: Mutating comparator fields while an item remains in the heap.
Follow-Up Questions: When is an indexed heap justified?

## Map

### Q-COL-MAP-001 - Map Contract
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does a `Map` represent, and how are keys distinguished?
Key Answer Points: It maps keys to values; key uniqueness follows the implementation's equality or ordering contract; null support varies by implementation.
Common Mistakes: Assuming all maps accept null keys or preserve order.
Follow-Up Questions: How do `containsKey` and `get` differ when a mapped value may be null?

### Q-COL-MAP-002 - Updating a Map Value
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Compare `putIfAbsent`, `computeIfAbsent`, and `merge` for initializing and aggregating values.
Key Answer Points: Their null and remapping semantics differ; choose the operation that expresses the intended atomic mapping update; callbacks should be short and avoid recursive map updates.
Common Mistakes: Assuming all three treat an existing null mapping identically.
Follow-Up Questions: Which map implementations make these operations atomic?

### Q-COL-MAP-003 - Map API Contract Evolution
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A public API returns a mutable map that callers use as both lookup data and configuration. How would you separate those responsibilities?
Key Answer Points: Define ownership and mutation semantics; expose immutable snapshots for lookup data; use a validated configuration API with explicit updates and versioning.
Common Mistakes: Returning an unmodifiable view over concurrently changing state without a consistency contract.
Follow-Up Questions: How would you publish configuration atomically?

## HashMap

### Q-COL-HASHMAP-001 - HashMap Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: How do `hashCode` and `equals` participate in a `HashMap` key lookup?
Key Answer Points: Hashing selects candidate bucket(s), and equality distinguishes matching keys; equal keys must have equal hash codes.
Common Mistakes: Assuming hash collisions cannot occur.
Follow-Up Questions: What is the expected lookup complexity?

### Q-COL-HASHMAP-002 - HashMap Resize and Capacity
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What causes a `HashMap` resize, and why can pre-sizing reduce rehash work for a known entry count?
Key Answer Points: Capacity and load factor determine resize thresholds; resizing redistributes entries; sizing should account for load factor and memory trade-offs.
Common Mistakes: Confusing capacity with current size.
Follow-Up Questions: What changed in collision handling in modern Java implementations?

### Q-COL-HASHMAP-003 - Hash Flooding and Untrusted Keys
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: An endpoint accepts attacker-controlled map keys and experiences degraded lookup performance. What mitigations and measurements would you consider?
Key Answer Points: Bound input size and key complexity; profile collision behavior; use appropriate validation or keyed data structures where relevant; understand implementation-specific collision defenses without relying on them as the sole control.
Common Mistakes: Assuming average O(1) means guaranteed constant time.
Follow-Up Questions: How can custom key hash functions create operational risk?

## LinkedHashMap

### Q-COL-LINKEDHASHMAP-001 - LinkedHashMap Ordering
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What ordering can `LinkedHashMap` preserve?
Key Answer Points: By default it preserves insertion order; it can also be configured for access order.
Common Mistakes: Assuming it is sorted by key.
Follow-Up Questions: What additional memory does ordering require?

### Q-COL-LINKEDHASHMAP-002 - Access-Order LRU Pattern
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How can access-order `LinkedHashMap` support a simple least-recently-used eviction policy?
Key Answer Points: Accesses move entries in encounter order; overriding `removeEldestEntry` can evict beyond a limit; concurrent access and exact cache requirements may need stronger tooling.
Common Mistakes: Treating this basic pattern as thread-safe or production-complete.
Follow-Up Questions: How would you test eviction after a read?

### Q-COL-LINKEDHASHMAP-003 - Cache Policy at Scale
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A local LRU cache has stale results across application instances and inconsistent eviction under load. How would you decide between local caching and a shared cache?
Key Answer Points: Define consistency, invalidation, latency, capacity, and failure behavior; measure hit ratio; use synchronization or a mature cache for local contention; consider distributed cache costs and stampede protection.
Common Mistakes: Assuming one local eviction policy provides cluster-wide consistency.
Follow-Up Questions: How can TTL and maximum size interact?

## TreeMap

### Q-COL-TREEMAP-001 - TreeMap Ordering
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What ordering and typical lookup complexity does `TreeMap` provide?
Key Answer Points: It orders keys by natural order or comparator and provides O(log n) basic operations.
Common Mistakes: Assuming insertion order is retained.
Follow-Up Questions: What happens when keys are not mutually comparable?

### Q-COL-TREEMAP-002 - Comparator Consistency with Equality
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What surprising behavior can occur if a `TreeMap` comparator considers two unequal keys equal?
Key Answer Points: The map treats keys that compare as zero as the same ordering position, so one mapping can replace or exclude the other even if `equals` differs.
Common Mistakes: Assuming comparator equality and object equality are interchangeable.
Follow-Up Questions: How can a secondary key make ordering total?

### Q-COL-TREEMAP-003 - Range Queries
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A service needs efficient time-range queries and ordered iteration. When is `TreeMap` appropriate, and what operational limits should be considered?
Key Answer Points: Navigable range views support ordered boundaries; assess update volume, memory overhead, comparator correctness, concurrent access, and whether a database index is more suitable.
Common Mistakes: Using an in-memory tree as a durable store.
Follow-Up Questions: How do inclusive and exclusive range endpoints work?

## ConcurrentHashMap

### Q-COL-CONCURRENTHASHMAP-001 - ConcurrentHashMap Purpose
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What problem does `ConcurrentHashMap` solve compared with an unsynchronized `HashMap`?
Key Answer Points: It supports concurrent access and atomic map operations with concurrency-aware implementation; it does not permit null keys or values.
Common Mistakes: Assuming every multi-step sequence becomes atomic.
Follow-Up Questions: How can `computeIfAbsent` help?

### Q-COL-CONCURRENTHASHMAP-002 - Atomic Compound Updates
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why is `if (!map.containsKey(k)) map.put(k, v)` unsafe under concurrent access, and what operation can replace it?
Key Answer Points: Another thread can act between the two calls; use an atomic map operation such as `putIfAbsent` or suitable `compute` logic.
Common Mistakes: Assuming thread-safe individual methods make a compound workflow atomic.
Follow-Up Questions: What restrictions should a remapping function follow?

### Q-COL-CONCURRENTHASHMAP-003 - Hot-Key Contention
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A concurrent counter map performs poorly because a few keys receive most updates. How would you measure and mitigate contention?
Key Answer Points: Profile key distribution and contention; consider `LongAdder` for high-contention statistics, sharding, or aggregation; preserve read/consistency requirements and bound cardinality.
Common Mistakes: Replacing all values with `LongAdder` without accounting for exact snapshot semantics.
Follow-Up Questions: When is `ConcurrentHashMap` size only an estimate during updates?

## Comparable and Comparator

### Q-COL-ORDER-001 - Comparable Versus Comparator
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Distinguish `Comparable` from `Comparator`.
Key Answer Points: `Comparable` defines a type's natural ordering through `compareTo`; `Comparator` defines an external or alternative ordering.
Common Mistakes: Reversing their roles.
Follow-Up Questions: How can comparators be composed?

### Q-COL-ORDER-002 - Comparator Contract
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can an inconsistent comparator break sorting or ordered collections?
Key Answer Points: Ordering must be sign-consistent and transitive; zero-equivalence affects sorted sets/maps; overflow-prone subtraction can violate ordering.
Common Mistakes: Returning only -1 or 1 and never zero for equal values.
Follow-Up Questions: How can `thenComparing` express tie-breakers?

### Q-COL-ORDER-003 - Evolving Natural Order
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A domain object has several valid orderings, but one is embedded in `compareTo` and used by persisted sorted indexes. How would you evolve ordering safely?
Key Answer Points: Keep natural ordering stable where it is a contract; use explicit comparators for use-case-specific sorts; assess comparator equality and persisted index compatibility before changing behavior.
Common Mistakes: Modifying `compareTo` without reviewing `TreeSet`/`TreeMap` effects.
Follow-Up Questions: What does consistency with `equals` mean?

## Fail-Fast and Fail-Safe Iterators

### Q-COL-ITERATOR-001 - Iterator Modification Rules
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does fail-fast mean for a collection iterator?
Key Answer Points: It may detect structural modification outside the iterator and throw `ConcurrentModificationException`; this is best-effort bug detection, not a synchronization guarantee.
Common Mistakes: Treating fail-fast as a thread-safety mechanism.
Follow-Up Questions: How can an iterator remove the current item safely?

### Q-COL-ITERATOR-002 - Snapshot and Weakly Consistent Iterators
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Contrast snapshot iteration with weakly consistent iteration in concurrent collections.
Key Answer Points: A snapshot iterator traverses a captured state; a weakly consistent iterator may reflect some concurrent updates without failing fast; exact semantics are implementation-specific.
Common Mistakes: Using “fail-safe” as a formal universal Java iterator category.
Follow-Up Questions: What memory cost can snapshot copying introduce?

### Q-COL-ITERATOR-003 - Concurrent Traversal Contract
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A monitoring task iterates a live map while updates continue. What consistency does the report require, and how should the collection and traversal be chosen?
Key Answer Points: Clarify point-in-time versus approximate reporting; select snapshot, weakly consistent traversal, or explicit locking accordingly; document omissions/duplicates and measure copy or contention costs.
Common Mistakes: Assuming any iterator produces a transactionally consistent snapshot.
Follow-Up Questions: How can snapshot creation be made bounded?
