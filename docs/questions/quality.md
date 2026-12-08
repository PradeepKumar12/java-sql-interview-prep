# Quality Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage.

## Clean Code

### Q-QUALITY-CLEAN-001 - Readable Code
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Name practical characteristics of clean, maintainable code.
Key Answer Points: Clear names, focused responsibilities, explicit contracts, low duplication where meaningful, and tests for observable behavior.
Common Mistakes: Equating clean code with short code or personal formatting preference.
Follow-Up Questions: When is duplication preferable to premature abstraction?

### Q-QUALITY-CLEAN-002 - Hidden Side Effects
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: A method named `getAccount()` also updates balances and sends notifications. How would you improve its contract?
Key Answer Points: Separate query from command behavior; use names that disclose side effects; make transaction and failure boundaries explicit.
Common Mistakes: Renaming without separating responsibilities.
Follow-Up Questions: How does command-query separation help callers?

### Q-QUALITY-CLEAN-003 - Consistent Codebase Standards
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: Teams disagree on style and abstractions across a large codebase. How would you establish standards without blocking delivery?
Key Answer Points: Automate objective formatting/lint rules; document a small set of design conventions; use review for semantic concerns; evolve standards based on recurring defects.
Common Mistakes: Turning subjective preferences into brittle mandatory rules.
Follow-Up Questions: Which checks belong in CI?

## Refactoring

### Q-QUALITY-REFACTOR-001 - Refactoring Definition
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What distinguishes refactoring from a behavior-changing rewrite?
Key Answer Points: Refactoring changes internal structure while preserving externally observable behavior; tests and small steps provide safety.
Common Mistakes: Combining broad behavior changes with structural cleanup.
Follow-Up Questions: What is a characterization test?

### Q-QUALITY-REFACTOR-002 - Refactoring Legacy Code
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How would you change a large legacy method that has little test coverage?
Key Answer Points: Capture current behavior with focused characterization tests; extract seams and small units; change incrementally; preserve error and side-effect semantics.
Common Mistakes: Rewriting the whole method based only on intended behavior.
Follow-Up Questions: How can dependency injection create a test seam?

### Q-QUALITY-REFACTOR-003 - Refactor Under Delivery Pressure
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A risky refactor is requested during a critical release. How would you decide scope and sequence?
Key Answer Points: Assess defect risk and rollback options; separate required fix from optional cleanup; add tests/metrics; use incremental changes behind compatibility boundaries.
Common Mistakes: Expanding scope because adjacent code is unattractive.
Follow-Up Questions: When is a strangler migration safer?

## Debugging

### Q-QUALITY-DEBUG-001 - Debugging Process
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Describe a repeatable process for debugging a defect.
Key Answer Points: Reproduce, gather evidence, isolate variables, form/test hypotheses, identify root cause, fix, and add a regression test.
Common Mistakes: Editing code before reproducing or preserving evidence.
Follow-Up Questions: How can a minimal reproducer help?

### Q-QUALITY-DEBUG-002 - Intermittent Failure
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How would you investigate a failure that occurs only intermittently in production?
Key Answer Points: Correlate logs, traces, metrics, versions, and input conditions; preserve timestamps and identifiers; avoid adding noisy instrumentation; reproduce concurrency or timing conditions.
Common Mistakes: Assuming nondeterminism means no root cause.
Follow-Up Questions: How can deterministic seeds aid reproduction?

### Q-QUALITY-DEBUG-003 - Production Debugging Safety
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A live defect requires diagnosis, but heap dumps and verbose logs may expose sensitive data or affect service health. How do you investigate safely?
Key Answer Points: Use least-invasive telemetry first; assess data sensitivity and operational impact; secure and restrict diagnostic artifacts; sample or capture during a controlled window; define retention and cleanup.
Common Mistakes: Collecting or sharing production dumps without access controls.
Follow-Up Questions: How can tracing provide evidence with less data exposure?

## Code Review

### Q-QUALITY-REVIEW-001 - Effective Code Review
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What should a code review prioritize?
Key Answer Points: Correctness, security, maintainability, tests, and consistency with established conventions; comments should be actionable and respectful.
Common Mistakes: Focusing only on formatting that tools can automate.
Follow-Up Questions: How should reviewers handle uncertain assumptions?

### Q-QUALITY-REVIEW-002 - Reviewing a Risky Change
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: A patch changes retries, transactions, and error mapping together. What questions would you ask before approval?
Key Answer Points: Clarify failure semantics, idempotency, transaction boundaries, compatibility, tests for partial failure, observability, and rollback.
Common Mistakes: Approving from the happy-path diff alone.
Follow-Up Questions: How can smaller patches improve review confidence?

### Q-QUALITY-REVIEW-003 - Review Throughput and Ownership
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: Reviews are delayed because one senior engineer approves every change. How would you improve throughput without weakening risk controls?
Key Answer Points: Define code ownership by domain and risk; automate checks; distribute reviewer knowledge; require escalation only for high-risk changes; audit outcomes and incidents.
Common Mistakes: Removing all review requirements to reduce queue time.
Follow-Up Questions: How can risk-based review policies be measured?

## Performance

### Q-QUALITY-PERF-001 - Performance Measurement
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Why should performance optimization begin with measurement?
Key Answer Points: Profiling identifies actual bottlenecks; changes should be evaluated against representative workloads and correctness.
Common Mistakes: Optimizing code based on intuition or one microbenchmark.
Follow-Up Questions: What is the difference between latency and throughput?

### Q-QUALITY-PERF-002 - Latency Distribution
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can average latency hide a serious user-facing performance problem?
Key Answer Points: Averages obscure tail latency; inspect percentiles, workload segments, queue time, and dependency timing.
Common Mistakes: Reporting only mean response time.
Follow-Up Questions: What do p95 and p99 represent?

### Q-QUALITY-PERF-003 - Performance Regression Gate
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A new release improves average throughput but worsens p99 latency and memory use. How would you decide whether to roll back or adjust?
Key Answer Points: Compare SLOs and workload mix; identify affected endpoints and resource ceilings; correlate profiles and GC/queue metrics; use staged rollout and explicit rollback thresholds.
Common Mistakes: Optimizing a single metric while violating user-facing objectives.
Follow-Up Questions: How can load tests avoid coordinated omission?
