# Concurrency Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage.

## Multithreading

### Q-CONC-MULTITHREADING-001 - Thread Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Distinguish a process from a thread, and describe two ways to start work on a Java thread.
Key Answer Points: A process has its own execution/resources; threads share process memory; implement `Runnable`/`Callable` and submit to an executor, or use `Thread` when direct lifecycle control is required.
Common Mistakes: Calling `run()` and assuming it starts a new thread.
Follow-Up Questions: Why is an executor generally preferred?

### Q-CONC-MULTITHREADING-002 - Shared Mutable State
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Two threads increment the same counter one million times without synchronization. Why can the final result be smaller than two million?
Key Answer Points: Increment is a read-modify-write sequence; interleavings can lose updates; use synchronization, atomic operations, or partitioned reduction.
Common Mistakes: Assuming an `int` read/write makes increment atomic.
Follow-Up Questions: How does `AtomicInteger` implement atomic updates?

### Q-CONC-MULTITHREADING-003 - Concurrency Model Review
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A service adds threads to increase throughput, but latency and context switching rise. How would you identify the bottleneck and redesign concurrency?
Key Answer Points: Profile CPU, blocking, queueing, and downstream limits; bound concurrency; separate CPU-bound from I/O-bound work; measure throughput and tail latency under realistic load.
Common Mistakes: Equating thread count with throughput.
Follow-Up Questions: How can Little's Law inform queue and concurrency limits?

## Synchronization

### Q-CONC-SYNCHRONIZATION-001 - Synchronized Blocks
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What mutual-exclusion and visibility guarantees does `synchronized` provide?
Key Answer Points: It provides monitor mutual exclusion and a happens-before relationship between unlock and subsequent lock on the same monitor.
Common Mistakes: Assuming synchronization on different locks coordinates access.
Follow-Up Questions: What is the lock identity for a synchronized instance method?

### Q-CONC-SYNCHRONIZATION-002 - Lock Granularity
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What trade-offs arise when synchronizing an entire method versus only the shared-state update?
Key Answer Points: Coarse locks simplify invariants but reduce concurrency; narrow locks can improve concurrency but risk inconsistent state and lock-order complexity.
Common Mistakes: Narrowing locks without preserving compound invariants.
Follow-Up Questions: How can lock contention be measured?

### Q-CONC-SYNCHRONIZATION-003 - Locking Across Callbacks
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A synchronized method invokes user-provided callbacks while holding its monitor. What deadlock and latency risks exist, and how would you restructure it?
Key Answer Points: Callbacks may block, re-enter, or acquire locks in conflicting order; capture state under lock and invoke external code outside it when semantics permit.
Common Mistakes: Calling arbitrary external code while holding a lock.
Follow-Up Questions: What consistency window does moving the callback outside the lock create?

## Volatile

### Q-CONC-VOLATILE-001 - Volatile Visibility
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What visibility guarantee does `volatile` provide?
Key Answer Points: A write happens-before subsequent reads of the same volatile variable; it does not make compound operations atomic.
Common Mistakes: Using volatile for `count++`.
Follow-Up Questions: When is volatile suitable for a stop flag?

### Q-CONC-VOLATILE-002 - Double-Checked Locking
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why must a lazily initialized singleton field be volatile for correct double-checked locking in modern Java?
Key Answer Points: Volatile prevents unsafe publication/reordering and provides visibility; synchronization protects initialization; initialization-on-demand holder is often simpler.
Common Mistakes: Omitting volatile or assuming the pattern is safe on every historical Java memory model.
Follow-Up Questions: What other initialization strategy avoids explicit locking?

### Q-CONC-VOLATILE-003 - Replacing Volatile State
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A volatile configuration reference points to an object whose fields are mutated after publication. Why may readers still observe inconsistent configuration?
Key Answer Points: Volatile safely publishes the reference, not an atomic multi-field mutation protocol; use immutable snapshots and replace the reference atomically, or synchronize compound updates.
Common Mistakes: Treating volatile as recursively applying to object fields.
Follow-Up Questions: How can versioned immutable snapshots support reloads?

## Locks

### Q-CONC-LOCKS-001 - Explicit Locks
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What capability does `ReentrantLock` provide that a basic synchronized block does not directly expose?
Key Answer Points: Explicit lock/unlock, timed and interruptible acquisition, and optional fairness; every successful lock must be released in `finally`.
Common Mistakes: Forgetting `unlock()` on exceptional paths.
Follow-Up Questions: What is a condition variable?

### Q-CONC-LOCKS-002 - ReadWriteLock Trade-Off
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: When might a `ReadWriteLock` help, and why can it perform worse than a single lock?
Key Answer Points: It can allow concurrent reads when reads dominate and critical sections are substantial; bookkeeping, contention, write starvation, and short operations can erase benefits.
Common Mistakes: Assuming more lock modes automatically increase throughput.
Follow-Up Questions: What is lock downgrading?

### Q-CONC-LOCKS-003 - Lock Ordering
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: Two operations acquire account locks in caller-supplied order and occasionally deadlock. How would you make multi-object locking safe?
Key Answer Points: Establish a global deterministic lock order or use a deadlock-avoidance strategy; handle identity collisions and timeouts; keep critical sections short and test opposing requests.
Common Mistakes: Relying on scheduling luck or adding arbitrary sleeps.
Follow-Up Questions: What are the trade-offs of try-lock with timeout and retry?

## Deadlock

### Q-CONC-DEADLOCK-001 - Deadlock Conditions
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Name the four Coffman conditions associated with deadlock.
Key Answer Points: Mutual exclusion, hold-and-wait, no preemption, and circular wait.
Common Mistakes: Confusing deadlock with starvation or livelock.
Follow-Up Questions: Which condition can lock ordering prevent?

### Q-CONC-DEADLOCK-002 - Diagnosing a Thread Dump
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What evidence in a Java thread dump indicates a monitor deadlock?
Key Answer Points: Threads are blocked waiting for locks held by one another; JVM deadlock detection may report a cycle and lock ownership.
Common Mistakes: Treating every `BLOCKED` thread as a deadlock.
Follow-Up Questions: Which tooling can capture repeated thread dumps?

### Q-CONC-DEADLOCK-003 - Production Deadlock Recovery
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A production worker pool stops making progress while health checks still respond. Describe a safe investigation and mitigation sequence.
Key Answer Points: Capture thread dumps and lock cycles before restart; correlate stuck requests and lock owners; apply a bounded mitigation only after preserving diagnostics; fix lock ordering/callback behavior and add regression tests.
Common Mistakes: Restarting repeatedly without collecting evidence; treating a timeout as a root-cause fix.
Follow-Up Questions: How can observability distinguish deadlock from slow downstream I/O?

## Executor Framework

### Q-CONC-EXECUTOR-001 - ExecutorService Purpose
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Why use `ExecutorService` instead of creating a new thread for each task?
Key Answer Points: It separates task submission from execution, reuses managed workers, and supports lifecycle and result handling.
Common Mistakes: Never shutting down an application-owned executor.
Follow-Up Questions: How do `execute` and `submit` differ?

### Q-CONC-EXECUTOR-002 - Future and Cancellation
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What does cancelling a `Future` guarantee, and why must task code cooperate with interruption?
Key Answer Points: Cancellation may request interruption; it cannot forcibly stop arbitrary code; tasks should check interruption and clean up resources.
Common Mistakes: Swallowing `InterruptedException` without restoring status or stopping.
Follow-Up Questions: How should a caller handle task exceptions?

### Q-CONC-EXECUTOR-003 - Executor Lifecycle
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A service creates executors per request and leaves them running. How would you redesign ownership, shutdown, and task rejection behavior?
Key Answer Points: Use managed long-lived executors with explicit lifecycle; bound queues and concurrency; choose rejection policy; await termination during shutdown and instrument saturation.
Common Mistakes: Using unbounded queues or silently discarding work.
Follow-Up Questions: How should shutdown handle in-flight tasks?

## Thread Pools

### Q-CONC-POOL-001 - Pool Sizing
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Why can suitable pool sizes differ for CPU-bound and blocking tasks?
Key Answer Points: CPU-bound work competes for processors; blocking workloads need concurrency to cover wait time but must respect downstream limits.
Common Mistakes: Applying a single fixed formula without measuring workload.
Follow-Up Questions: What metrics inform pool tuning?

### Q-CONC-POOL-002 - Queueing and Rejection
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How can an unbounded executor queue hide overload, and what happens when a bounded queue fills?
Key Answer Points: Unbounded queues can grow latency and memory use; bounded queues force an explicit rejection or backpressure policy.
Common Mistakes: Assuming a pool's maximum size is reached when an unbounded queue is used.
Follow-Up Questions: How should rejection be surfaced to callers?

### Q-CONC-POOL-003 - Pool Isolation
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A slow reporting task exhausts the same pool used for request-critical work. How would you isolate workloads without oversubscribing the host?
Key Answer Points: Separate pools or bulkheads by workload; bound each pool and queue; reserve capacity based on service objectives; measure aggregate CPU, memory, and downstream concurrency.
Common Mistakes: Creating unlimited pools or setting independent maxima that exceed system capacity.
Follow-Up Questions: When are virtual threads a better fit than platform-thread pools?

## CompletableFuture

### Q-CONC-CF-001 - CompletableFuture Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is a `CompletableFuture`, and how do `thenApply` and `thenCompose` differ?
Key Answer Points: It represents a potentially incomplete result; `thenApply` maps a value, while `thenCompose` flattens a stage-returning function.
Common Mistakes: Creating nested futures when composition is intended.
Follow-Up Questions: How does `thenAccept` differ?

### Q-CONC-CF-002 - Async Execution and Exceptions
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Where does an `Async` continuation run by default, and how can failures be recovered or observed?
Key Answer Points: Async methods without an executor commonly use the common pool; provide an executor when needed; use `exceptionally`, `handle`, or `whenComplete` according to transformation versus observation semantics.
Common Mistakes: Blocking immediately with `join()` and defeating composition.
Follow-Up Questions: How do cancellation and timeout propagate through a chain?

### Q-CONC-CF-003 - Coordinating Fan-Out Requests
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: An endpoint fans out to several services and waits for all results. How would you set deadlines, handle partial failure, and prevent one slow dependency from holding the response indefinitely?
Key Answer Points: Use explicit timeouts and executor ownership; define all-or-nothing versus partial results; cancel or ignore late work appropriately; propagate trace context and measure each dependency.
Common Mistakes: Calling `allOf` without a timeout or failure policy.
Follow-Up Questions: How would you preserve cancellation across composed stages?
