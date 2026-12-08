# Backend Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage.

## SQL

### Q-BACKEND-SQL-001 - Relational Query Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Explain the roles of `SELECT`, `WHERE`, `GROUP BY`, and `HAVING`.
Key Answer Points: `WHERE` filters rows before grouping; `GROUP BY` forms groups; `HAVING` filters groups; `SELECT` projects output.
Common Mistakes: Using `HAVING` for every row filter or filtering aggregates in `WHERE`.
Follow-Up Questions: How does `NULL` affect comparisons?

### Q-BACKEND-SQL-002 - Join and Index Choice
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: A query joining orders to customers is slow. What would you inspect before adding an index?
Key Answer Points: Examine the execution plan, cardinality, predicates, join keys, existing indexes, data distribution, and write cost; verify the query returns correct rows.
Common Mistakes: Indexing every referenced column without measuring.
Follow-Up Questions: When can a composite index help?

### Q-BACKEND-SQL-003 - Production Query Regression
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A report query times out after data growth while OLTP writes slow down after new indexes were added. How would you balance read performance and write cost?
Key Answer Points: Measure plans and workload; use targeted or covering indexes where beneficial; consider pagination, pre-aggregation, and workload separation; roll out changes with monitoring and rollback.
Common Mistakes: Optimizing one query without considering write amplification and lock impact.
Follow-Up Questions: When is a materialized view appropriate?

## JDBC

### Q-BACKEND-JDBC-001 - JDBC Steps
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Describe the basic JDBC flow for executing a parameterized query.
Key Answer Points: Obtain a connection, prepare a statement, bind parameters, execute, consume results, and close resources; try-with-resources supports cleanup.
Common Mistakes: Building SQL with string concatenation for user input.
Follow-Up Questions: Why prefer `PreparedStatement`?

### Q-BACKEND-JDBC-002 - Resource and Transaction Ownership
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Which JDBC resources should be closed, and who should own commit/rollback?
Key Answer Points: Close result sets, statements, and owned connections; transaction ownership should be explicit and consistent with connection pooling and application boundaries.
Common Mistakes: Closing a shared connection unexpectedly or relying on garbage collection.
Follow-Up Questions: What does auto-commit do?

### Q-BACKEND-JDBC-003 - Connection Pool Exhaustion
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A service's connection pool is exhausted although database CPU is moderate. How would you distinguish leaks, long transactions, and pool undersizing?
Key Answer Points: Inspect active/idle/wait metrics, borrow duration, stack traces, slow queries, and transaction scope; ensure every path returns connections; tune pool size against DB limits only after root cause.
Common Mistakes: Increasing pool size without checking database capacity.
Follow-Up Questions: What is the effect of holding a connection during remote calls?

## JPA

### Q-BACKEND-JPA-001 - JPA Purpose
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does JPA define, and how does it relate to a provider such as Hibernate?
Key Answer Points: JPA is a persistence specification/API; providers implement it and supply runtime behavior.
Common Mistakes: Treating JPA and Hibernate as interchangeable names.
Follow-Up Questions: What is an entity?

### Q-BACKEND-JPA-002 - Entity Lifecycle
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Explain transient, managed, detached, and removed entity states.
Key Answer Points: Transient is not managed; managed is tracked by a persistence context; detached is no longer tracked; removed is scheduled for deletion.
Common Mistakes: Assuming every Java object with an entity annotation is currently managed.
Follow-Up Questions: What does `merge` return?

### Q-BACKEND-JPA-003 - N+1 Query Diagnosis
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: An endpoint issues one query for a page of orders and one query per order for items. How would you confirm and address the N+1 pattern?
Key Answer Points: Inspect SQL counts and traces; choose fetch joins, entity graphs, or batch fetching based on result shape; avoid cartesian explosion and paginate safely; test query counts.
Common Mistakes: Making every association eager.
Follow-Up Questions: Why can pagination with collection fetch joins be problematic?

## Hibernate

### Q-BACKEND-HIBERNATE-001 - Hibernate Session
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is a Hibernate persistence context/session responsible for?
Key Answer Points: It manages entity identity and lifecycle within a unit of work, tracks changes, and coordinates persistence operations.
Common Mistakes: Sharing a session across concurrent threads.
Follow-Up Questions: What is the first-level cache?

### Q-BACKEND-HIBERNATE-002 - Lazy Loading
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can accessing a lazy association after a session closes fail?
Key Answer Points: The proxy needs an active persistence context to fetch data; define fetch boundaries or map required data within the transaction.
Common Mistakes: Enabling global eager loading to hide every lazy-loading failure.
Follow-Up Questions: How can DTO projections help?

### Q-BACKEND-HIBERNATE-003 - Persistence Context Growth
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A batch import uses one session for hundreds of thousands of entities and memory grows continuously. How would you control persistence-context and JDBC batching costs?
Key Answer Points: Process bounded chunks; flush and clear deliberately; configure JDBC batch size; measure transaction and lock duration; preserve restart/idempotency behavior.
Common Mistakes: Clearing without flushing or breaking required transaction semantics.
Follow-Up Questions: When should a bulk update bypass entity lifecycle?

## Transactions

### Q-BACKEND-TRANSACTIONS-001 - ACID
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Explain atomicity, consistency, isolation, and durability.
Key Answer Points: Atomicity groups changes; consistency preserves constraints; isolation governs concurrent visibility; durability preserves committed results.
Common Mistakes: Treating isolation as a guarantee against every application-level race.
Follow-Up Questions: What is a dirty read?

### Q-BACKEND-TRANSACTIONS-002 - Isolation and Lost Updates
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How can two transactions overwrite each other's changes, and what database or application techniques prevent it?
Key Answer Points: Read-modify-write races can lose updates; use optimistic versioning, appropriate locking/isolation, atomic updates, or serialization of the operation.
Common Mistakes: Assuming `READ COMMITTED` prevents all lost updates.
Follow-Up Questions: What is optimistic locking?

### Q-BACKEND-TRANSACTIONS-003 - Transaction Boundary Across Services
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: An operation updates a database and calls an external payment provider inside one transaction. What failure modes and redesigns should be considered?
Key Answer Points: Database transactions cannot atomically cover a remote provider; avoid holding locks during network calls; use idempotency, outbox/saga workflows, and reconciliation for partial failure.
Common Mistakes: Assuming rollback undoes a successful external side effect.
Follow-Up Questions: How should compensation be modeled?

## Spring Core

### Q-BACKEND-SPRINGCORE-001 - Dependency Injection
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is dependency injection, and what benefit does constructor injection provide?
Key Answer Points: The container supplies dependencies; constructor injection makes required dependencies explicit and supports immutable fields and straightforward tests.
Common Mistakes: Confusing dependency injection with service location.
Follow-Up Questions: How does bean scope affect lifecycle?

### Q-BACKEND-SPRINGCORE-002 - Bean Lifecycle
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: At a high level, how does Spring create and initialize a bean?
Key Answer Points: The container instantiates, injects dependencies, runs lifecycle callbacks and post-processors, then manages the bean according to scope.
Common Mistakes: Relying on initialization order without an explicit dependency.
Follow-Up Questions: What does a bean post-processor do?

### Q-BACKEND-SPRINGCORE-003 - Circular Dependency
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: Spring reports a circular dependency between services. How would you decide whether to break the cycle or use a framework workaround?
Key Answer Points: Identify responsibilities and direction of dependencies; extract a cohesive collaborator or event boundary; avoid lazy/proxy workarounds unless lifecycle semantics are justified.
Common Mistakes: Treating circular construction as only a configuration problem.
Follow-Up Questions: How can dependency inversion help?

## Spring Boot

### Q-BACKEND-BOOT-001 - Spring Boot Purpose
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does Spring Boot add on top of the Spring ecosystem?
Key Answer Points: Opinionated auto-configuration, starter dependencies, embedded-server support, and operational conveniences; it does not remove the need to understand underlying behavior.
Common Mistakes: Calling Boot a separate replacement for Spring Framework.
Follow-Up Questions: How can auto-configuration be overridden?

### Q-BACKEND-BOOT-002 - Configuration Precedence
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: A property differs between local and production environments. How would you trace which Spring Boot configuration source wins?
Key Answer Points: Inspect active profiles, environment variables, command-line arguments, config files, and property-source precedence; avoid printing secrets.
Common Mistakes: Editing a file without checking deployment overrides.
Follow-Up Questions: How should secrets be supplied?

### Q-BACKEND-BOOT-003 - Startup Regression
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A Boot application's startup time increases after adding dependencies and component scanning. How would you isolate and safely reduce the delay?
Key Answer Points: Capture startup diagnostics; inspect auto-configuration conditions, classpath, scanning scope, initialization work, and remote calls; optimize proven hotspots and retain required beans.
Common Mistakes: Excluding auto-configuration blindly.
Follow-Up Questions: Which work should be moved out of startup?

## Spring Security

### Q-BACKEND-SECURITY-001 - Authentication and Authorization
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Distinguish authentication from authorization.
Key Answer Points: Authentication establishes identity; authorization decides what that identity may do.
Common Mistakes: Treating a valid login as permission for every resource.
Follow-Up Questions: Where should authorization checks occur?

### Q-BACKEND-SECURITY-002 - Security Filter Chain
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How does a security filter chain process an HTTP request, and why does filter ordering matter?
Key Answer Points: Filters perform ordered authentication, context, exploit protection, and authorization tasks; incorrect ordering can bypass or break expected behavior.
Common Mistakes: Adding a custom filter without understanding chain position and exception translation.
Follow-Up Questions: How are stateless bearer tokens handled?

### Q-BACKEND-SECURITY-003 - Authorization Regression
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A refactor moves authorization from service methods to controller annotations, and background jobs now bypass checks. How would you establish a consistent policy?
Key Answer Points: Place authorization at boundaries covering all callers; use method-level/service policies where appropriate; test HTTP and non-HTTP paths; default deny and audit decisions.
Common Mistakes: Relying only on UI or controller visibility.
Follow-Up Questions: How do tenant-scoped authorization rules affect data access?

## REST

### Q-BACKEND-REST-001 - REST Resource Design
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What makes an HTTP API resource-oriented, and how do methods such as GET and POST differ?
Key Answer Points: Resources have stable identifiers; HTTP methods express semantics; GET is safe and idempotent, while POST commonly creates or triggers processing.
Common Mistakes: Using HTTP verbs without regard to their semantics.
Follow-Up Questions: What does idempotent mean for PUT?

### Q-BACKEND-REST-002 - Status Codes and Error Contract
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How should an API distinguish validation errors, missing resources, conflicts, and unexpected server failures?
Key Answer Points: Use suitable status codes and a stable error body; avoid leaking internal details; provide correlation identifiers and consistent field-level validation.
Common Mistakes: Returning 200 for every outcome.
Follow-Up Questions: When is 409 appropriate?

### Q-BACKEND-REST-003 - Backward-Compatible API Evolution
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A mobile client may remain on an old version for months. How would you evolve a REST contract safely?
Key Answer Points: Prefer additive compatible changes; measure client adoption; define deprecation and sunset policy; version only for meaningful incompatibility; contract-test older clients.
Common Mistakes: Renaming/removing fields without usage evidence or migration.
Follow-Up Questions: How should unknown response fields be handled by clients?

## Microservices

### Q-BACKEND-MICROSERVICES-001 - Service Boundary
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is a useful reason to split a system into services, and what new costs follow?
Key Answer Points: Independent ownership/deployment or scaling can justify boundaries; network failure, data consistency, observability, and operations become harder.
Common Mistakes: Splitting by database table or assuming services are always more scalable.
Follow-Up Questions: What is a modular monolith?

### Q-BACKEND-MICROSERVICES-002 - Synchronous Dependency Chain
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How does a long synchronous service call chain affect availability and latency?
Key Answer Points: Latency accumulates and availability compounds; use timeouts, bounded retries, bulkheads, caching, or asynchronous workflows where requirements allow.
Common Mistakes: Retrying every failure immediately without a budget.
Follow-Up Questions: How should trace context propagate?

### Q-BACKEND-MICROSERVICES-003 - Service Decomposition
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A proposed decomposition creates many cross-service transactions and shared database tables. How would you assess and reshape the boundaries?
Key Answer Points: Follow business capabilities and ownership; reduce chatty synchronous coupling; establish data ownership; model eventual consistency and migration; consider keeping a modular monolith if distribution adds no value.
Common Mistakes: Treating database-per-service as a mechanical first step.
Follow-Up Questions: How can a strangler migration reduce risk?

## Kafka

### Q-BACKEND-KAFKA-001 - Kafka Concepts
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Explain topics, partitions, offsets, and consumer groups.
Key Answer Points: Topics contain partitioned logs; offsets identify positions; consumer groups divide partition work among consumers while tracking progress.
Common Mistakes: Assuming Kafka messages are removed immediately after consumption.
Follow-Up Questions: What limits parallelism within a consumer group?

### Q-BACKEND-KAFKA-002 - Delivery and Idempotency
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can a consumer process a message more than once, and how should business effects remain safe?
Key Answer Points: Retries and commit timing can cause redelivery; make handlers idempotent or deduplicate by stable event ID; coordinate database updates and offsets carefully.
Common Mistakes: Claiming exactly-once broker semantics automatically make external side effects exactly once.
Follow-Up Questions: What is the outbox pattern?

### Q-BACKEND-KAFKA-003 - Consumer Lag Incident
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: Consumer lag rises after a deployment while broker health is normal. How would you triage and recover without causing duplicate side effects or overload?
Key Answer Points: Compare production rate and processing throughput; inspect partition skew, errors, rebalances, downstream latency, and deployment changes; scale within partition limits; control replay and idempotency.
Common Mistakes: Adding consumers beyond partition count or replaying blindly.
Follow-Up Questions: How do poison messages affect a partition?

## Redis

### Q-BACKEND-REDIS-001 - Redis Use Cases
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Name common Redis use cases and one reason it should not automatically replace a relational database.
Key Answer Points: Cache, counters, ephemeral coordination, and data structures; durability, query needs, memory cost, and consistency determine suitability.
Common Mistakes: Treating Redis as an unlimited, durable cache.
Follow-Up Questions: What is a TTL?

### Q-BACKEND-REDIS-002 - Cache Invalidation
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Compare write-through and cache-aside approaches, including one invalidation risk.
Key Answer Points: Cache-aside loads on miss and requires explicit invalidation/TTL; write-through updates cache along with writes but introduces consistency and failure-order concerns.
Common Mistakes: Assuming a TTL alone guarantees acceptable freshness.
Follow-Up Questions: How can cache stampedes be controlled?

### Q-BACKEND-REDIS-003 - Cache Outage
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: Redis becomes unavailable and all requests fall through to the database, which then saturates. What protections and recovery plan would you design?
Key Answer Points: Use bounded fallback concurrency, circuit breaking, rate limiting, stale responses where safe, and load shedding; restore gradually and monitor cache warm-up.
Common Mistakes: Unbounded database fallback or a synchronized cache refill storm.
Follow-Up Questions: How should critical and optional cached data differ?

## Docker

### Q-BACKEND-DOCKER-001 - Container Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does a container image provide, and how does a running container relate to it?
Key Answer Points: An image is an immutable layered template; a container is an isolated runtime instance with writable/runtime state.
Common Mistakes: Treating a container as a full virtual machine.
Follow-Up Questions: Why should containers be replaceable?

### Q-BACKEND-DOCKER-002 - Image Size and Security
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How can a multi-stage build reduce image size and exposure?
Key Answer Points: Separate build tools from runtime artifacts; use minimal trusted base images, pin/update dependencies, run non-root, and scan images.
Common Mistakes: Copying credentials or build caches into final layers.
Follow-Up Questions: Why can deleting a secret in a later layer fail to remove it from image history?

### Q-BACKEND-DOCKER-003 - Container Starts Then Exits
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A container works locally but exits in production. What evidence and configuration would you inspect first?
Key Answer Points: Read process logs and exit code; verify entrypoint, signals, environment/config, filesystem permissions, health checks, resource limits, and external dependencies.
Common Mistakes: Keeping a container alive with a dummy command rather than fixing the process.
Follow-Up Questions: How should an application handle SIGTERM?

## Kubernetes

### Q-BACKEND-K8S-001 - Kubernetes Pod and Deployment
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What roles do a Pod and Deployment serve?
Key Answer Points: A Pod is a schedulable runtime unit; a Deployment manages desired replicas and rollout of stateless workloads.
Common Mistakes: Treating a Pod as a durable identity.
Follow-Up Questions: What does a Service provide?

### Q-BACKEND-K8S-002 - Readiness and Liveness Probes
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How do readiness and liveness probes differ, and what can go wrong if they are configured identically?
Key Answer Points: Readiness controls traffic eligibility; liveness triggers restart when a process is irrecoverably unhealthy; aggressive probes can cause restart loops or remove capacity during slow startup.
Common Mistakes: Using liveness to check every downstream dependency.
Follow-Up Questions: When is a startup probe useful?

### Q-BACKEND-K8S-003 - Rollout Failure
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A rollout passes readiness but causes elevated errors under real traffic. How would you contain impact and improve deployment safety?
Key Answer Points: Roll back or halt rollout; inspect versioned metrics and logs; validate probes and resource requests; use canaries, compatibility checks, and automated SLO gates.
Common Mistakes: Assuming a healthy process means healthy business behavior.
Follow-Up Questions: How should database migrations be sequenced for rollback?
