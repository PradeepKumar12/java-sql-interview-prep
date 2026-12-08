# Backend Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage.

## SQL

### Q-BACKEND-SQL-001 - Relational Query Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Explain the roles of `SELECT`, `WHERE`, `GROUP BY`, and `HAVING`. Using the schema and data below, write one SQL query that returns each department having at least two active employees, with the active-employee count and total salary for that department.

Table schema:
```sql
CREATE TABLE employee (
    employee_id INTEGER PRIMARY KEY,
    department VARCHAR(30) NOT NULL,
    salary INTEGER NOT NULL,
    employment_status VARCHAR(8) NOT NULL
);
```

Sample data:
```sql
INSERT INTO employee (employee_id, department, salary, employment_status) VALUES
    (1, 'Engineering', 90000, 'ACTIVE'),
    (2, 'Engineering', 70000, 'ACTIVE'),
    (3, 'Sales',       60000, 'ACTIVE'),
    (4, 'Sales',       70000, 'ACTIVE'),
    (5, 'HR',          50000, 'ACTIVE'),
    (6, 'Engineering', 55000, 'INACTIVE');
```

Exact SQL query task:
```sql
SELECT
    department,
    COUNT(*) AS employee_count,
    SUM(salary) AS total_salary
FROM employee
WHERE employment_status = 'ACTIVE'
GROUP BY department
HAVING COUNT(*) >= 2
ORDER BY department;
```

Expected Output: not verified

| department | employee_count | total_salary |
| --- | ---: | ---: |
| Engineering | 2 | 160000 |
| Sales | 2 | 130000 |

Key Answer Points: `WHERE employment_status = 'ACTIVE'` filters inactive and active rows before grouping, so `Engineering` totals do not include employee 6; `GROUP BY department` creates one group per department; aggregate expressions calculate the count and salary sum for each group; `HAVING COUNT(*) >= 2` filters groups after aggregation; `SELECT` projects `department`, `employee_count`, and `total_salary`; `ORDER BY department` makes the two output rows deterministic. SQL clause execution generally follows filtering, grouping, aggregate calculation, group filtering, projection, and ordering.
Common Mistakes: Using `HAVING` to test `employment_status`, filtering aggregate counts in `WHERE`, using the aggregate aliases in `WHERE`, or forgetting that `HAVING` is evaluated after `GROUP BY`.
Follow-Up Questions: How does `NULL` affect comparisons and aggregate functions, and how would the query change if you also needed to include departments with no active employees?

### Q-BACKEND-SQL-002 - Join and Index Choice
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: A query joining orders to customers is slow. What would you inspect before adding an index?

Table Schema:

```sql
CREATE TABLE customers (
    customer_id   INTEGER PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    customer_status VARCHAR(20) NOT NULL
);

CREATE TABLE orders (
    order_id     INTEGER PRIMARY KEY,
    customer_id  INTEGER NOT NULL,
    order_status VARCHAR(20) NOT NULL,
    order_amount DECIMAL(10, 2) NOT NULL,
    order_date   DATE NOT NULL,
    CONSTRAINT fk_orders_customer
        FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
);
```

Sample Data:

```text
customers
customer_id | customer_name | customer_status
1           | Acme          | ACTIVE
2           | Northwind     | ACTIVE
3           | Globex        | INACTIVE

orders
order_id | customer_id | order_status | order_amount | order_date
101      | 1           | PAID         | 250.00       | 2026-11-02
102      | 1           | OPEN         | 75.00        | 2026-11-10
103      | 2           | PAID         | 500.00       | 2026-11-12
104      | 2           | CANCELLED    | 20.00        | 2026-10-01
105      | 3           | PAID         | 100.00       | 2026-11-15
```

Exact SQL Query Task: Write one query that returns each customer's `customer_id`, `customer_name`, the number of `PAID` orders, and the sum of `order_amount` for `PAID` orders dated on or after `2026-11-01`. Include only customers that have at least one matching paid order. Return the rows ordered by `customer_name`, ascending.

```sql
SELECT c.customer_id,
       c.customer_name,
       COUNT(o.order_id) AS paid_order_count,
       SUM(o.order_amount) AS paid_order_total
FROM customers c
JOIN orders o
  ON o.customer_id = c.customer_id
WHERE o.order_status = 'PAID'
  AND o.order_date >= DATE '2026-11-01'
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_name ASC;
```

Expected Output: not verified

| customer_id | customer_name | paid_order_count | paid_order_total |
| ---: | --- | ---: | ---: |
| 1 | Acme | 1 | 250.00 |
| 3 | Globex | 1 | 100.00 |
| 2 | Northwind | 1 | 500.00 |

Key Answer Points: Inspect the actual execution plan and estimated versus actual row counts, predicate selectivity, join method and join order, whether the join key columns are indexed, existing index definitions and data distribution, and the likely cost of reads and writes; check whether a targeted composite or covering index matches the filter and join pattern; confirm that the proposed change preserves the correct result, does not over-index the table, and improves the measured workload rather than just changing the plan. In this example, `orders(customer_id)`, plus an index strategy involving `order_status` and `order_date` if those predicates are selective, could be considered for the join and filtering pattern.
Common Mistakes: Indexing every referenced column, ignoring existing indexes or execution-plan cardinality estimates, evaluating an index only on unrepresentative data, choosing a large covering index for low-cardinality filters, forgetting foreign-key and write costs, or failing to verify the result set.
Follow-Up Questions: When can a composite index help, and how would you use a baseline, `EXPLAIN` or `EXPLAIN ANALYZE`, and a representative workload to decide whether the index is beneficial?

### Q-BACKEND-SQL-003 - Production Query Regression
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A report query times out after data growth while OLTP writes slow down after new indexes were added. How would you balance read performance and write cost?

Table Schema:

```sql
CREATE TABLE customers (
    customer_id     INTEGER PRIMARY KEY,
    customer_name   VARCHAR(100) NOT NULL,
    customer_status VARCHAR(20) NOT NULL
);

CREATE TABLE orders (
    order_id     INTEGER PRIMARY KEY,
    customer_id  INTEGER NOT NULL,
    order_status VARCHAR(20) NOT NULL,
    order_amount DECIMAL(10, 2) NOT NULL,
    order_date   DATE NOT NULL,
    CONSTRAINT fk_orders_customer
        FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
);
```

Sample Data:

```text
customers
customer_id | customer_name | customer_status
1           | Acme          | ACTIVE
2           | Northwind     | ACTIVE
3           | Globex        | INACTIVE

orders
order_id | customer_id | order_status | order_amount | order_date
101      | 1           | PAID         | 250.00       | 2026-11-02
102      | 1           | OPEN         | 75.00        | 2026-11-10
103      | 2           | PAID         | 500.00       | 2026-11-12
104      | 2           | CANCELLED    | 20.00        | 2026-10-01
105      | 3           | PAID         | 100.00       | 2026-11-15
```

Exact SQL Query Task: Write one query that reports, for active customers only, the daily `PAID` order count and `PAID` order amount for November 2026. Return one row per matching `order_date`, with columns `order_date`, `paid_order_count`, and `paid_order_amount`, ordered by `order_date` ascending.

```sql
SELECT o.order_date,
       COUNT(*) AS paid_order_count,
       SUM(o.order_amount) AS paid_order_amount
FROM customers c
JOIN orders o
  ON o.customer_id = c.customer_id
WHERE c.customer_status = 'ACTIVE'
  AND o.order_status = 'PAID'
  AND o.order_date >= DATE '2026-11-01'
  AND o.order_date <  DATE '2026-12-01'
GROUP BY o.order_date
ORDER BY o.order_date ASC;
```

Expected Output: not verified

| order_date | paid_order_count | paid_order_amount |
| --- | ---: | ---: |
| 2026-11-02 | 1 | 250.00 |
| 2026-11-12 | 1 | 500.00 |

Key Answer Points: Capture baseline latency and throughput for both the report workload and OLTP writes, inspect the actual execution plan and estimated versus actual row counts, identify the most selective predicate and join path, and verify that existing indexes support `orders.customer_id` and the report date/status filters. Consider a targeted composite or covering index only after testing, such as a date/status pattern that matches the production distribution, plus the customer join key when needed; consider excluding low-value indexes, partitioning or archiving old orders, pagination or a bounded reporting window, pre-aggregated daily totals, a read replica or workload queue, and avoiding expensive work in the OLTP transaction. Roll out one change at a time with a representative workload, lock/write-overhead measurements, monitoring, an index-usage check, and a rollback plan. Preserve the exact result set and use a materialized view or pre-aggregation only when the required freshness allows it.
Common Mistakes: Optimizing only the report, indexing every filter column, assuming a covering index is always faster, ignoring index-maintenance write and lock cost, testing on a table with unrepresentative data distribution, using a wide date range or loading all rows to the application, or deploying a schema change without rollback and monitoring.
Follow-Up Questions: What freshness and consistency guarantees would determine whether to use a read replica, a materialized view, or pre-aggregated daily totals, and how would you measure whether each index is used without exceeding write-budget limits?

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
Educational context: Replace the generic bootstrap, topic, and group values below with deployment-specific values. These snippets require only the Kafka client library and no credentials, authentication configuration, or external service. They are intentionally small and demonstrate the terminology from the question.

Java producer example — code not verified:

```java
import java.util.Properties;
import java.util.concurrent.Future;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;

public class KafkaOrderProducerExample {
    public static void main(String[] args) throws Exception {
        Properties properties = new Properties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "broker-host.example:9092"); // Generic placeholder
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());

        // Educational durability settings: keep these for demonstration,
        // but tune request and retry behavior for production requirements.
        properties.put(ProducerConfig.ACKS_CONFIG, "all");
        properties.put(ProducerConfig.RETRIES_CONFIG, 3);

        try (KafkaProducer<String, String> producer =
                     new KafkaProducer<>(properties)) {
            // The key chooses a partition consistently: order-101 data remains
            // ordered for that key within a partition.
            ProducerRecord<String, String> event = new ProducerRecord<>(
                    "orders-topic", // Generic placeholder
                    "order-101",
                    "{\"orderId\":\"order-101\",\"status\":\"CREATED\"}");

            Future<RecordMetadata> result = producer.send(event);
            RecordMetadata metadata = result.get(); // Wait only for teaching clarity
            System.out.println("topic=" + metadata.topic()
                    + ", partition=" + metadata.partition()
                    + ", offset=" + metadata.offset());
        }
    }
}
```

Java consumer example — code not verified:

```java
import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

public class KafkaOrderConsumerExample {
    public static void main(String[] args) {
        Properties properties = new Properties();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "broker-host.example:9092"); // Generic placeholder
        properties.put(ConsumerConfig.GROUP_ID_CONFIG,
                "orders-consumer-group"); // Generic placeholder
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName());
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName());
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);

        try (KafkaConsumer<String, String> consumer =
                     new KafkaConsumer<>(properties)) {
            consumer.subscribe(Collections.singletonList("orders-topic"));

            while (true) {
                ConsumerRecords<String, String> records =
                        consumer.poll(Duration.ofMillis(100));

                for (ConsumerRecord<String, String> record : records) {
                    System.out.println("topic=" + record.topic()
                            + ", partition=" + record.partition()
                            + ", offset=" + record.offset()
                            + ", key=" + record.key()
                            + ", value=" + record.value());
                    // In a real application, perform the business side effect here.
                }

                if (!records.isEmpty()) {
                    // Commit only after the polled records have been processed.
                    // This is illustrative and helps explain offsets; commit policy
                    // may differ in a real application (including retries and idempotency).
                    consumer.commitSync();
                }
            }
        }
    }
}
```

Key Answer Points: A topic is a logical stream of events, and a topic is split into partitions that are append-only ordered logs; a partition stores an offset for each record, so an offset identifies a record position, not a count of currently retained messages. Partition leadership and the key may affect placement, while a record key helps route related events to the same partition. A consumer group is a set of cooperative consumers for a topic; the group assigns partitions to members and tracks committed offsets so processing can resume or be redistributed. The producer example sends a keyed order event and prints its topic, partition, and offset; the consumer example belongs to one consumer group, polls the same topic, prints those partition and offset values, and commits positions only after processing its batch. Retention and compaction are broker policies and consume independently of the committed group offset.
Common Mistakes: Assuming Kafka messages are removed immediately after consumption, assuming offsets are global across a topic instead of per partition, assuming a consumer group provides more parallelism than the topic has partitions, or assuming manual and automatic offset commits have identical failure and retry behavior.
Follow-Up Questions: What limits parallelism within a consumer group, and how would rebalance, duplicate delivery, or a crash after processing before committing affect correctness?

### Q-BACKEND-KAFKA-002 - Delivery and Idempotency
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why can a consumer process a message more than once, and how should business effects remain safe?
Java producer example — code not verified:

```java
import java.util.Properties;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

public class IdempotentOrderProducerExample {
    public static void main(String[] args) throws Exception {
        Properties properties = new Properties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "broker-host.example:9092"); // Generic placeholder
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());

        properties.put(ProducerConfig.ACKS_CONFIG, "all");
        properties.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        properties.put(ProducerConfig.RETRIES_CONFIG, Integer.MAX_VALUE);
        properties.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 5);

        // A transactional example: use a stable, unique transactional.id per
        // application instance or deployment and provide a real broker endpoint.
        properties.put(ProducerConfig.TRANSACTIONAL_ID_CONFIG,
                "order-producer-instance-placeholder");

        try (KafkaProducer<String, String> producer =
                     new KafkaProducer<>(properties)) {
            producer.initTransactions();
            producer.beginTransaction();
            try {
                String eventId = "order-event-101"; // Stable business event ID
                ProducerRecord<String, String> event = new ProducerRecord<>(
                        "orders-topic", // Generic placeholder
                        eventId,
                        "{\"orderId\":\"order-101\",\"status\":\"CREATED\"}");

                producer.send(event).get();
                producer.commitTransaction();
            } catch (Exception failure) {
                producer.abortTransaction();
                throw failure;
            }
        }
    }
}
```

Java transactional consumer example — code not verified:

```java
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

public class TransactionalOrderConsumerExample {
    public static void main(String[] args) {
        Properties producerProperties = new Properties();
        producerProperties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "broker-host.example:9092"); // Generic placeholder
        producerProperties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());
        producerProperties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());
        producerProperties.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        producerProperties.put(ProducerConfig.ACKS_CONFIG, "all");
        producerProperties.put(ProducerConfig.TRANSACTIONAL_ID_CONFIG,
                "order-consumer-instance-placeholder");

        Properties consumerProperties = new Properties();
        consumerProperties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "broker-host.example:9092"); // Generic placeholder
        consumerProperties.put(ConsumerConfig.GROUP_ID_CONFIG,
                "order-processors"); // Generic placeholder
        consumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName());
        consumerProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName());
        consumerProperties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        consumerProperties.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");
        consumerProperties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        try (KafkaConsumer<String, String> consumer =
                     new KafkaConsumer<>(consumerProperties);
             KafkaProducer<String, String> producer =
                     new KafkaProducer<>(producerProperties)) {
            producer.initTransactions();
            consumer.subscribe(Collections.singletonList("orders-topic"));

            while (true) {
                ConsumerRecords<String, String> records =
                        consumer.poll(Duration.ofMillis(100));

                if (records.isEmpty()) {
                    continue;
                }

                producer.beginTransaction();
                try {
                    Map<TopicPartition, OffsetAndMetadata> offsets = new HashMap<>();
                    for (ConsumerRecord<String, String> record : records) {
                        String stableEventId = record.key();
                        // Before an external side effect, check/insert stableEventId
                        // in a database uniqueness table (for example, processed_events).
                        // Use the same transaction as the business update when possible.
                        ProducerRecord<String, String> output =
                                new ProducerRecord<>(
                                        "processed-orders-topic",
                                        stableEventId,
                                        "processed:" + record.value());
                        producer.send(output);

                        offsets.put(
                                new TopicPartition(record.topic(), record.partition()),
                                new OffsetAndMetadata(record.offset() + 1));
                    }
                    producer.sendOffsetsToTransaction(
                            offsets,
                            consumer.groupMetadata());
                    producer.commitTransaction();
                } catch (Exception failure) {
                    producer.abortTransaction();
                    // Retry or route the record to a dead-letter topic/queue
                    // according to the application's retry policy.
                }
            }
        }
    }
}
```

Key Answer Points: Producer retries can repeat a broker write, and crash windows around processing or offset commits can make an event appear again even though no duplicate broker record was created; disabling auto-commit alone is not enough, because committing an offset must happen only after processing has completed or is recoverably represented. Idempotent producer configuration prevents broker retries for the same producer session from creating duplicate Kafka records, while `acks=all` requires acknowledgement by the configured in-sync replicas. A transactional producer can atomically publish multiple Kafka records and, from a Kafka consumer, commit the consumed offsets with the output records; `read_committed` hides uncommitted transactions to a Kafka consumer. Kafka transactions protect Kafka-to-Kafka processing but do not atomically include a separate database or external payment provider. Make database or external effects safe by using a stable event ID with a unique constraint/deduplication table, an inbox/outbox record, or the provider's own idempotency key, and coordinate the database update and deduplication record in the same local transaction. On failure, retry, skip only after a documented terminal-error policy, or send to a dead-letter topic; replay from retained offsets or republish for recovery only after checking idempotency.
Common Mistakes: Claiming exactly-once broker semantics automatically make external side effects exactly once; committing offsets before the handler finishes; using a generated retry key instead of the stable business event ID; relying only on an application memory cache for deduplication; reusing or omitting a transactional ID; assuming `read_committed` repairs a non-idempotent handler; or holding a database transaction while a Kafka transaction or remote call waits indefinitely.
Follow-Up Questions: What is the outbox pattern, how would you make deduplication durable across consumer restarts, and which offsets and records must be visible in a Kafka transaction for a read-process-write workflow?

### Q-BACKEND-KAFKA-003 - Consumer Lag Incident
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: Consumer lag rises after a deployment while broker health is normal. How would you triage and recover without causing duplicate side effects or overload?

Java producer example (`not verified`): Use the stable business key as the Kafka key so records for the same entity remain on the same partition and are consumed in key-preserving order. An explicit partition should be used only for a deliberate routing requirement; it bypasses normal key-based partition selection.

```java
import java.util.Properties;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

public class LagAwareProducer {
    public static void main(String[] args) throws Exception {
        Properties properties = new Properties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "<BROKER_ADDRESSES>");
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());
        properties.put(ProducerConfig.ACKS_CONFIG, "all");
        properties.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        properties.put(ProducerConfig.RETRIES_CONFIG, Integer.MAX_VALUE);

        String topic = "<ORDERS_TOPIC>";
        try (KafkaProducer<String, String> producer =
                     new KafkaProducer<>(properties)) {
            String accountId = "<STABLE_ACCOUNT_ID>";
            String eventJson = "<EVENT_JSON>";

            // Records with the same accountId use the same partition.
            ProducerRecord<String, String> record =
                    new ProducerRecord<>(topic, accountId, eventJson);
            producer.send(record).get();
        }
    }
}
```

Java consumer example (`not verified`): Commit offsets only after processing and lag-control checks succeed. The loop processes each partition sequentially, tracks the next offset, and sends a documented poison record to a dead-letter topic rather than repeatedly blocking that partition.

```java
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

public class LagAwareConsumer {
    public static void main(String[] args) {
        Properties consumerProperties = new Properties();
        consumerProperties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "<BROKER_ADDRESSES>");
        consumerProperties.put(ConsumerConfig.GROUP_ID_CONFIG,
                "<CONSUMER_GROUP>");
        consumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName());
        consumerProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName());
        consumerProperties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        consumerProperties.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 50);
        consumerProperties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        Properties producerProperties = new Properties();
        producerProperties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "<BROKER_ADDRESSES>");
        producerProperties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());
        producerProperties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());
        producerProperties.put(ProducerConfig.ACKS_CONFIG, "all");
        producerProperties.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);

        try (KafkaConsumer<String, String> consumer =
                     new KafkaConsumer<>(consumerProperties);
             KafkaProducer<String, String> deadLetterProducer =
                     new KafkaProducer<>(producerProperties)) {
            consumer.subscribe(Collections.singletonList("<ORDERS_TOPIC>"));

            while (!Thread.currentThread().isInterrupted()) {
                ConsumerRecords<String, String> batch =
                        consumer.poll(Duration.ofMillis(100));
                Map<TopicPartition, OffsetAndMetadata> offsets = new HashMap<>();

                for (TopicPartition partition : batch.partitions()) {
                    long nextOffset = -1;
                    ConsumerRecord<String, String> failed = null;
                    try {
                        for (ConsumerRecord<String, String> record :
                                batch.records(partition)) {
                            failed = record;
                            // Preserve key order; do not parallelize side effects
                            // for one key unless the downstream is demonstrated
                            // to be safe.
                            processDownstream(record.key(), record.value());
                            nextOffset = record.offset() + 1;
                        }
                    } catch (RuntimeException transientOrPoison) {
                        // If the exception is terminal, publish the failed record
                        // to a dead-letter topic and commit past it. Otherwise,
                        // pause the partition and retry without committing.
                        boolean isTerminalPoison = classifyAsTerminal(
                                transientOrPoison);
                        if (isTerminalPoison) {
                            if (failed != null) {
                                deadLetterProducer.send(new ProducerRecord<>(
                                        "<ORDERS_DLT_TOPIC>",
                                        failed.key(),
                                        failed.value())).get();
                            }
                            offsets.put(partition,
                                    new OffsetAndMetadata(failed.offset() + 1));
                        } else {
                            if (nextOffset >= 0) {
                                offsets.put(partition,
                                        new OffsetAndMetadata(nextOffset));
                            }
                            consumer.pause(Collections.singleton(partition));
                            try {
                                Thread.sleep(250);
                            } catch (InterruptedException interrupted) {
                                Thread.currentThread().interrupt();
                            }
                            consumer.resume(Collections.singleton(partition));
                        }
                    }
                }
                if (!offsets.isEmpty()) {
                    consumer.commitSync(offsets);
                }
            }
        } catch (Exception configurationOrDeliveryFailure) {
            throw new IllegalStateException(
                    "Consumer stopped before a safe offset commit",
                    configurationOrDeliveryFailure);
        }
    }

    private static void processDownstream(String key, String value) {
        // Replace with a stable-event-ID deduplicated business operation.
    }

    private static boolean classifyAsTerminal(RuntimeException failure) {
        // Replace with an explicit application classification policy.
        return false;
    }
}
```

Key Answer Points: Compare producer throughput and consumer processed-throughput per partition, not only total lag; use consumer-group lag by partition and identify hot partitions, skewed keys, rebalances, processing exceptions, downstream saturation, and deployment changes. Kafka orders records within a partition, not across partitions; a stable key routes each entity to one partition and preserves its sequence unless the key or partition count changes. Partition count is the maximum concurrency for one key-preserving consumer group, so scaling beyond available partitions adds idle consumers. Add partitions with care because changing partition counts for existing keys can alter future key placement, and increase capacity by lowering poll/processing work or scaling only after measuring hot partitions and downstream limits. Commit offsets only after the local side effect or an explicit recovery record is durably represented, and use stable event or business IDs plus downstream idempotency for replay safety. Rate-limit polls and processing, pause overloaded partitions temporarily, and reroute only terminal poison messages to a dead-letter topic; retry transient failures without advancing the offset.
Common Mistakes: Adding consumers beyond partition count, replaying offsets blindly, relying on auto-commit, parallelizing records with the same key or partition without preserving required order, increasing partition count without measuring key skew or considering routing changes, pausing one partition but failing to resume it, or treating a dead-lettered record as successfully processed before its recovery is documented.
Follow-Up Questions: How do poison messages affect a partition, how would you monitor lag and skew independently, and what deployment-time partition or key strategy would preserve required ordering while allowing controlled scaling?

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
