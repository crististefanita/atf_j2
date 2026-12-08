# Eventuate LIVE composition

## At a glance

This package composes HTTP, Kafka and independent SQL for real orders. LIVE requires atf.eventuate.live.enabled=true and explicitly provisioned infrastructure.

| Entry | Responsibility |
|---|---|
| [LiveSettings](LiveSettings.java) | Explicit endpoints, SELECT-only credentials and default total/read budgets of 15 s / 2 s |
| [LiveDeadline](LiveDeadline.java) | Monotonic remaining time, never renewed between reads |
| [LiveLabSession](LiveLabSession.java) | Concrete HTTP, Kafka, witness and cleanup composition |
| [Readiness contract](readiness/README.md) | Ordered preconditions and refusal before dispatch |
| [LiveHttpClient](LiveHttpClient.java) | One HTTP attempt and one customer/order POST dispatch per instance, including failure |
| [Kafka observation](kafka/README.md) | Baseline, bounded polling and correlated terminal evidence |
| [LiveSqlWitness](sql/LiveSqlWitness.java) | Application schema mapping over the generic SQL executor |
| [LiveOrderScenario](LiveOrderScenario.java) | Admission, dispatch, terminal witnesses and finalization |
| [Owned cleanup](cleanup/README.md) | Exact data ownership, uncertainty and committed readback |

## One mutation, bounded observation

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["LIVE execution"]
        direction TB
    Prepare["Kafka, HTTP, CDC and SQL readiness"] -->|all preconditions before dispatch| Post["Customer / order POST"]
    Post -->|one dispatch per operation| Read["Observe order with GET"]
    Read -->|not terminal and budget remains| Read
    Read -->|terminal contract met| Kafka["Order and customer events"]
    Kafka -->|same remaining deadline| SQL["Independent SELECT"]
    SQL -->|supplies mapped rows| Result["Case-owned checks"]
    end
```

<details>
<summary><strong>Legend — dispatch and deadline</strong></summary>

- The scenario captures Kafka end offsets before dispatch. Unknown-customer selection skips customer creation; the order POST still has one dispatch.
- Only the GET observation loops. Prepare, HTTP, Kafka and SQL consume one original deadline; a failed read or publication cannot send the mutation again.
- The finalizers run on success and failure after the lab opens. Cleanup uses the existing read-timeout bound.
- Pending effects remain UNCERTAIN for explicit reconciliation.

</details>

<details>
<summary><strong>References — implementation and verification</strong></summary>

- [LIVE scenario](LiveOrderScenario.java)
- [Remaining deadline](LiveDeadline.java)
- [HTTP mutation guard](LiveHttpClient.java)
- [Original cause and finalizers](LiveCompletion.java)
- [Application criteria](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01)

</details>

## Evidence and refusal points

| Boundary | Retained evidence |
|---|---|
| Before POST | Kafka start offsets; customer/orders and CDC readiness; SQL shape, grants, unknown reference and cleanup authority |
| HTTP or convergence failure | Captured exchange, accepted prefix, terminal observation or error and original cause |
| Kafka witness | Explicit assignment, isolated group and matching terminal aggregate identities. Offset commits and auto-create are disabled. |
| SQL witness | Exact identity and DECIMAL mapping under a SELECT-only principal. Cleanup uses separate scoped privileges. |
| Finalization | Owned cleanup, final Kafka evidence and resource release. A secondary failure attaches to the primary cause. |

[Prepared cohort](../../../../../../../docs/reporting/ATF_Publication_Gate.md#validated-cohort) records the completed LIVE selections. [Cold readiness](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) and [Kafka retention limits](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-kafka-capture-121) remain open.
