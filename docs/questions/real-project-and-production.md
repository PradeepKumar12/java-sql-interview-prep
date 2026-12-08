# Real Project and Production Questions

Each sub-topic has Basic, Intermediate, and Advanced coverage.

## Real Project Scenarios

### Q-PROJECT-SCENARIO-001 - Explaining a Project Decision
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: Describe a technical decision from a project you worked on, including the problem, options considered, and outcome.
Key Answer Points: Give context, constraints, personal contribution, trade-offs, measurable outcome where available, and what you learned; do not claim unverifiable company-wide impact.
Common Mistakes: Describing only a technology list or taking credit for a team's work.
Follow-Up Questions: What would you change if you repeated the work?

### Q-PROJECT-SCENARIO-002 - Legacy Feature Delivery
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: You must add a feature to a legacy service with incomplete documentation. How would you learn the behavior and deliver safely?
Key Answer Points: Trace entry points and data flow; consult tests, logs, owners, and production contracts; add characterization tests; scope a backward-compatible change; monitor rollout.
Common Mistakes: Rewriting adjacent behavior before understanding dependencies.
Follow-Up Questions: How would you handle undocumented behavior that appears intentional?

### Q-PROJECT-SCENARIO-003 - Cross-Team Architecture Decision
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: Two teams disagree over owning a shared service contract, and both roadmaps depend on it. How would you reach and record a decision?
Key Answer Points: Clarify goals and constraints; compare options and ownership costs; involve affected stakeholders; record decision, risks, and revisit triggers; define migration and support responsibilities.
Common Mistakes: Escalating without presenting evidence or forcing consensus on every detail.
Follow-Up Questions: What belongs in an architecture decision record?

## Production Issues

### Q-PROJECT-PRODUCTION-001 - Incident Response Basics
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Question: During a production incident, what information should be established before changing the system?
Key Answer Points: User impact, start time, affected versions, recent changes, service health, and available rollback/mitigation options; communicate through the incident process.
Common Mistakes: Making speculative changes without preserving evidence.
Follow-Up Questions: How should incident roles be assigned?

### Q-PROJECT-PRODUCTION-002 - Regression After Deployment
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Error rates rise immediately after a deployment. How do you decide between rollback, forward fix, and traffic mitigation?
Key Answer Points: Compare error and SLO impact; inspect release-correlated telemetry; assess reversibility and data migrations; prefer the safest rapid mitigation and communicate status.
Common Mistakes: Continuing rollout while impact is unbounded.
Follow-Up Questions: What data migrations make rollback unsafe?

### Q-PROJECT-PRODUCTION-003 - Post-Incident Prevention
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A recurring incident has been mitigated several times but not eliminated. How would you lead a blameless review and ensure corrective actions reduce recurrence?
Key Answer Points: Reconstruct timeline and contributing conditions; distinguish mitigation from root causes; assign measurable owners/dates; improve detection and safeguards; review action effectiveness later.
Common Mistakes: Blaming an individual or recording vague actions such as “be more careful.”
Follow-Up Questions: How can incident metrics avoid discouraging reporting?
