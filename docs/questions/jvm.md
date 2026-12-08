# JVM Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage.

## Class Loading

### Q-JVM-CLASSLOADING-001 - Class Loading Stages
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Describe loading, linking, and initialization at a high level.
Key Answer Points: Loading creates class metadata; linking includes verification, preparation, and resolution; initialization runs class initialization logic.
Common Mistakes: Treating class loading as only reading a `.class` file.
Follow-Up Questions: When are static initializers run?

### Q-JVM-CLASSLOADING-002 - Class Loader Identity
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can two classes with the same fully qualified name still be incompatible at runtime?
Key Answer Points: Runtime type identity includes the defining class loader; separate loaders can define distinct types with the same name.
Common Mistakes: Assuming class name alone determines runtime identity.
Follow-Up Questions: How do parent delegation and plugin loaders interact?

### Q-JVM-CLASSLOADING-003 - Class Loader Leak
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: An application redeploys repeatedly and old classes remain in memory. What references and lifecycle boundaries would you inspect?
Key Answer Points: Look for thread context class loaders, static registries, executor threads, ThreadLocals, and callbacks retaining the loader; shut down and deregister resources during unload.
Common Mistakes: Assuming a class loader is collectible immediately after redeploy.
Follow-Up Questions: How can a heap dump show loader retention?

## Heap

### Q-JVM-HEAP-001 - Heap Purpose
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is the JVM heap used for, and how does it differ from a thread stack?
Key Answer Points: The heap stores objects and arrays shared by references; each thread has stack frames for method execution and local state.
Common Mistakes: Assuming every local variable is always physically stored on the stack.
Follow-Up Questions: What is a heap dump?

### Q-JVM-HEAP-002 - Heap Sizing and GC Pressure
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why might increasing `-Xmx` delay but not fix an out-of-memory condition?
Key Answer Points: If objects remain reachable or allocation outpaces collection, a larger heap only postpones exhaustion; inspect retained objects and allocation rate.
Common Mistakes: Treating heap size as a leak fix.
Follow-Up Questions: Which GC logs or metrics help diagnose pressure?

### Q-JVM-HEAP-003 - Heap Dump Investigation
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: Memory usage rises after each batch, but the live set is unclear. How would you collect and analyze evidence safely?
Key Answer Points: Capture heap histograms/dumps with operational safeguards; compare retained sizes and dominators across time; identify ownership path; protect sensitive data in dumps and validate after a fix.
Common Mistakes: Looking only at shallow object counts; ignoring dump size and sensitive contents.
Follow-Up Questions: How does retained size differ from shallow size?

## Stack

### Q-JVM-STACK-001 - Stack Frames
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What information is associated with a method's stack frame?
Key Answer Points: Execution state, local variables, operand stack, and return/exception context; each thread has its own call stack.
Common Mistakes: Saying all objects referenced by locals are stored in the frame.
Follow-Up Questions: What causes `StackOverflowError`?

### Q-JVM-STACK-002 - StackOverflowError Versus OutOfMemoryError
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Contrast a stack overflow with a heap out-of-memory error.
Key Answer Points: Stack overflow generally results from excessive call depth; heap exhaustion means the JVM cannot allocate required heap objects; investigate stack traces and memory evidence separately.
Common Mistakes: Treating them as the same memory area failure.
Follow-Up Questions: Can increasing thread stack size help, and what trade-off follows?

### Q-JVM-STACK-003 - Thread Count and Native Memory
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A process reaches native-memory limits despite a modest heap. What role can platform-thread stacks and thread count play?
Key Answer Points: Each platform thread consumes native resources including stack reservation; inspect thread count, stack size, direct buffers, metaspace, and other native allocations; bound thread creation.
Common Mistakes: Looking only at `-Xmx` when diagnosing process memory.
Follow-Up Questions: How do virtual threads alter the resource profile?

## Metaspace

### Q-JVM-METASPACE-001 - Metaspace Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is metaspace used for in HotSpot, and how does it differ from the Java heap?
Key Answer Points: It stores class metadata in native memory; it is distinct from the object heap and can grow subject to configuration and native-memory limits.
Common Mistakes: Calling metaspace the location for ordinary Java objects.
Follow-Up Questions: Which JVM option can cap metaspace?

### Q-JVM-METASPACE-002 - Metaspace Growth
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What kinds of application behavior can cause metaspace usage to grow continuously?
Key Answer Points: Repeated class generation/loading or class-loader retention can prevent metadata reclamation; inspect dynamic proxies, bytecode generation, and redeploy lifecycle.
Common Mistakes: Increasing the cap without investigating class-loader churn.
Follow-Up Questions: Under what condition can class metadata be unloaded?

### Q-JVM-METASPACE-003 - Diagnosing Metaspace Exhaustion
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A service fails with metaspace exhaustion after plugin reloads. How would you distinguish legitimate class growth from a class-loader leak?
Key Answer Points: Track loaded/unloaded class counts and loader identities; inspect heap references retaining loaders; compare after reload cycles; fix lifecycle cleanup before changing caps.
Common Mistakes: Assuming a larger metaspace limit cures loader leaks.
Follow-Up Questions: Which JFR or diagnostic commands can help?

## Garbage Collection

### Q-JVM-GC-001 - Garbage Collection Reachability
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: How does the JVM determine that an object is eligible for garbage collection?
Key Answer Points: Eligibility is based on reachability from GC roots, not merely whether application code intends to use the object again.
Common Mistakes: Assuming `System.gc()` guarantees collection.
Follow-Up Questions: Name common categories of GC roots.

### Q-JVM-GC-002 - Throughput and Pause Time
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Explain the trade-off between GC throughput and pause-time goals.
Key Answer Points: Collector choice and tuning balance application CPU availability, heap use, and latency pauses; evaluate actual workload and service objectives.
Common Mistakes: Assuming one collector is best for every workload.
Follow-Up Questions: What do allocation rate and live-set size tell you?

### Q-JVM-GC-003 - GC Pause Incident
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: Users report intermittent latency spikes that correlate with GC pauses. What evidence would you gather before changing collector or heap settings?
Key Answer Points: Correlate GC logs/JFR with request latency, allocation rate, live set, promotion, and CPU; reproduce realistic load; assess pause distribution and throughput; tune iteratively with rollback criteria.
Common Mistakes: Tuning from one pause or disabling collection.
Follow-Up Questions: How can allocation reduction improve latency?

## Memory Leaks

### Q-JVM-LEAK-001 - Java Memory Leak
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Can a garbage-collected Java program have a memory leak?
Key Answer Points: Yes; objects that are no longer useful but remain reachable cannot be collected.
Common Mistakes: Defining a leak only as unmanaged native memory.
Follow-Up Questions: What common references retain unused objects?

### Q-JVM-LEAK-002 - Common Retention Sources
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How can unbounded caches, listeners, and `ThreadLocal` values retain objects unexpectedly?
Key Answer Points: Long-lived roots retain values; lifecycle cleanup, bounded eviction, listener deregistration, and ThreadLocal removal are important.
Common Mistakes: Assuming weak references automatically provide a correct cache policy.
Follow-Up Questions: Why can pooled threads make ThreadLocal retention persistent?

### Q-JVM-LEAK-003 - Memory Leak Root Cause
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A service's post-GC live set grows steadily while request volume is stable. Describe a repeatable diagnosis and verification plan.
Key Answer Points: Compare heap dumps/histograms over time; inspect dominator and retaining paths; identify owner and lifecycle; fix and load-test; verify live-set plateau and guard with metrics.
Common Mistakes: Treating a single heap snapshot as proof; only restarting to restore memory.
Follow-Up Questions: How can allocation profiling distinguish churn from retention?
