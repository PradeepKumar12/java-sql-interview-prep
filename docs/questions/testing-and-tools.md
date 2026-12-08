# Testing and Tools Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage.

## JUnit

### Q-TOOLS-JUNIT-001 - Unit Test Structure
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What are the arrange, act, and assert phases of a unit test?
Key Answer Points: Arrange inputs/dependencies, act on the unit, assert observable outcomes; tests should be focused and repeatable.
Common Mistakes: Testing implementation details instead of behavior.
Follow-Up Questions: When is a parameterized test useful?

### Q-TOOLS-JUNIT-002 - JUnit 4 and JUnit 5
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Name a key API difference between JUnit 4 and JUnit 5 and how mixed test suites are supported.
Key Answer Points: JUnit 5 separates Platform, Jupiter, and Vintage; annotations and extension models differ; Vintage can run JUnit 3/4 tests on the platform.
Common Mistakes: Mixing imports from different versions unintentionally.
Follow-Up Questions: How do lifecycle annotations work in Jupiter?

### Q-TOOLS-JUNIT-003 - Flaky Test Investigation
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A test passes alone but fails in the full suite. How would you find and remove order or environment dependence?
Key Answer Points: Re-run with randomized order and repetition; inspect shared state, static data, clocks, ports, and parallelism; isolate fixtures and restore resources deterministically.
Common Mistakes: Adding retries that hide nondeterminism.
Follow-Up Questions: How can test isolation be verified in CI?

## Mockito

### Q-TOOLS-MOCKITO-001 - Mocking Purpose
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: When is a mock useful in a unit test?
Key Answer Points: It isolates a collaborator to control behavior and verify meaningful interactions; use real value objects where practical.
Common Mistakes: Mocking every object, including simple domain values.
Follow-Up Questions: How does a stub differ from a mock?

### Q-TOOLS-MOCKITO-002 - Interaction Versus State Verification
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: When should a test verify a collaborator call rather than only assert returned state?
Key Answer Points: Verify interactions when they are part of the contract, such as publishing a required event; prefer state/output assertions for implementation-independent behavior.
Common Mistakes: Verifying every call and making tests brittle.
Follow-Up Questions: What is an argument captor useful for?

### Q-TOOLS-MOCKITO-003 - Over-Mocking
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A refactor breaks many tests because mocks encode private call sequences, although behavior is unchanged. How would you improve test boundaries?
Key Answer Points: Test public behavior; replace unnecessary mocks with fakes or real collaborators; reserve interaction checks for externally significant effects; use integration tests for wiring.
Common Mistakes: Responding by removing all tests or asserting private implementation details.
Follow-Up Questions: How can contract tests cover multiple implementations?

## Maven

### Q-TOOLS-MAVEN-001 - Maven Lifecycle
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What is a Maven lifecycle, and how do phases such as `test` and `package` relate?
Key Answer Points: Lifecycle phases run in order; invoking a later phase executes preceding phases and their bound goals.
Common Mistakes: Treating a plugin goal and lifecycle phase as the same concept.
Follow-Up Questions: What is the role of `pom.xml`?

### Q-TOOLS-MAVEN-002 - Dependency Scope
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: How do common Maven dependency scopes affect compile, test, and runtime classpaths?
Key Answer Points: `compile` is broad default scope; `test` is test-only; `provided` is expected from the runtime/container; `runtime` is needed at runtime but not compile.
Common Mistakes: Packaging container-provided dependencies unintentionally.
Follow-Up Questions: How do transitive dependencies enter the graph?

### Q-TOOLS-MAVEN-003 - Reproducible Build
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: Builds differ between developer machines and CI. How would you make dependency resolution and build outputs more reproducible?
Key Answer Points: Pin plugin/dependency versions; use a controlled JDK and settings; inspect effective POM and dependency tree; avoid mutable snapshots for releases; verify clean builds.
Common Mistakes: Relying on locally cached artifacts as proof of reproducibility.
Follow-Up Questions: What is dependency convergence?

## Gradle

### Q-TOOLS-GRADLE-001 - Gradle Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does a Gradle build script configure?
Key Answer Points: Plugins, tasks, dependencies, repositories, and project conventions; the wrapper pins the Gradle distribution for a project.
Common Mistakes: Depending on an arbitrary globally installed Gradle version.
Follow-Up Questions: What files make up the Gradle wrapper?

### Q-TOOLS-GRADLE-002 - Task Configuration and Execution
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Why should Gradle task configuration avoid doing expensive work eagerly?
Key Answer Points: Configuration happens before task execution; lazy providers and task registration avoid unnecessary work and support configuration avoidance.
Common Mistakes: Performing network or filesystem work during configuration.
Follow-Up Questions: How do task dependencies affect execution order?

### Q-TOOLS-GRADLE-003 - Build Cache Correctness
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A build cache returns stale generated output after a task input changes. How would you find the incorrect cache contract?
Key Answer Points: Declare all task inputs and outputs; remove hidden environment dependencies; verify task up-to-date/cache annotations; test clean and cached builds for equivalent artifacts.
Common Mistakes: Disabling the entire cache without identifying undeclared inputs.
Follow-Up Questions: What makes a task safely cacheable?

## Git

### Q-TOOLS-GIT-001 - Commit and Branch Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: What does a Git commit represent, and how does a branch relate to commits?
Key Answer Points: A commit records a snapshot and parent history; a branch is a movable reference to a commit.
Common Mistakes: Treating a branch as a separate copy of all files.
Follow-Up Questions: What is a merge commit?

### Q-TOOLS-GIT-002 - Rebase Versus Merge
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Compare rebase and merge for integrating a feature branch.
Key Answer Points: Merge preserves branch topology and may create a merge commit; rebase replays commits and changes their identities; choose based on collaboration and history policy.
Common Mistakes: Rebasing commits already shared without coordinating.
Follow-Up Questions: How can conflicts be resolved safely?

### Q-TOOLS-GIT-003 - Safe History Recovery
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A developer accidentally commits a secret and pushes it. What immediate response and history-remediation steps are required?
Key Answer Points: Revoke/rotate the credential first; notify relevant owners; remove it from reachable history using approved procedures; coordinate force-push and downstream cleanup; audit logs and prevent recurrence with secret scanning.
Common Mistakes: Assuming deleting the file in a later commit revokes the exposed secret.
Follow-Up Questions: Which artifacts may retain the old commit?
