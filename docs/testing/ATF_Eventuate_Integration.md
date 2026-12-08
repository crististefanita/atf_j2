# Eventuate integration boundary

## At a glance

J2 exercises Eventuate through real HTTP, Kafka and SQL in the prepared laboratory. The [qualified cohort](../reporting/ATF_Publication_Gate.md#validated-cohort) covers the three order outcomes.

## How a LIVE order gains independent witnesses

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    IDs["Owned order and customer"] -->|poll by order| Http["HTTP state"]
    IDs -->|match terminal events| Kafka["Kafka events"]
    IDs -->|read committed rows| Sql["SQL witness"]
    Http -->|compare state| Checks["Independent assertions"]
    Kafka -->|compare identities| Checks
    Sql -->|compare effects| Checks
```

<details>
<summary><strong>Legend — admission and witness order</strong></summary>

- The arrows show which facts contribute to the assertions. The scenario reads HTTP, then Kafka, then SQL under the original run deadline.
- After successful admission, record Kafka end offsets and dispatch each POST once. The unknown-customer case dispatches only the order POST.
- Test expectations define the outcome. HTTP, Kafka and SQL contribute separate observations to the assertions.

</details>

<details>
<summary><strong>References — composition and witnesses</strong></summary>

- [Scenario orchestration](../../atf-test-eventuate/src/main/java/atf/eventuate/live/LiveOrderScenario.java)
- [Terminal Kafka correlation](../../atf-test-eventuate/src/main/java/atf/eventuate/live/kafka/KafkaCorrelation.java)
- [Independent JDBC witness](../../atf-test-eventuate/src/main/java/atf/eventuate/live/sql/LiveSqlWitness.java)
- [Expected comparison ownership](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/e2e/support/LiveOrderChecks.java)

</details>

## What survives a failure

| Boundary | Evidence and cleanup |
|---|---|
| Readiness refused | Persist the readiness failure and zero business dispatches. |
| A mutation was attempted | Track only the owned order and customer. Cleanup records uncertainty when terminal ownership cannot be proven. |
| A witness or assertion fails | Retain captured evidence and the original cause. Secondary finalizer failures remain attached to that cause. |
| The path completes | Commit verified owned-data cleanup before a successful invocation qualifies for publication. |

[LIVE runtime and cleanup](../../atf-test-eventuate/src/main/java/atf/eventuate/live/README.md) defines the cleanup boundaries. [Report qualification](../reporting/ATF_Publication_Gate.md) checks the original artifacts.

## Current boundaries

| Investigating | Owning guide |
|---|---|
| An invocation stopped before POST | [Readiness checks](../../atf-test-eventuate/src/main/java/atf/eventuate/live/readiness/README.md) |
| Order and customer events did not correlate | [Kafka observation](../../atf-test-eventuate/src/main/java/atf/eventuate/live/kafka/README.md) |
| A JDBC read or domain comparison failed | [Eventuate SQL witnesses](../../atf-test-eventuate/src/main/java/atf/eventuate/sql/README.md) and [generic SQL capture](../../atf-sql/README.md) |
| A dispatched operation has an uncertain outcome | [Owned-data cleanup](../../atf-test-eventuate/src/main/java/atf/eventuate/live/cleanup/README.md) |
| The laboratory needs to be prepared | [Setup recipe](../../atf-setup/README_Eventuate.md) |

The cohort verified CDC readiness and the pinned application schema. [Feedback](../feedback/runtime/ATF_Eventuate_Feedback.md) retains cold-start readiness, duplicate delivery and CQRS criteria.
