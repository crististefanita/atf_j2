# J2 testing strategy

## At a glance

<!-- atf:test-strategy-owner -->

This is the single normative J2 strategy. The [execution guide](testing/ATF_Testing_Guide.md) selects commands; module/package READMEs own detailed contracts. Published platform tests remain at J0, while J2 qualifies its own adapters and oracles.

## Choose the evidence boundary

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["Evidence boundaries"]
        direction TB
    Scope["Question under test"] -->|deterministic behavior| Component["MOCK / H2 component"]
    Scope -->|actual client infrastructure| Integration["Kafka / SQL integration"]
    Scope -->|business saga and CDC| App["Prepared application E2E"]
    Component -->|qualifies fixtures only| Audit["Owned comparisons and report"]
    Integration -->|qualifies selected route| Audit
    App -->|requires actual application proof| Audit
    end
```

<details>
<summary><strong>Legend — test level and current scope</strong></summary>

- The branches choose a verification boundary; they do not upgrade one kind of evidence into another. Independent expected values remain case-owned.
- MOCK/H2 components and governance run locally without an emulator. Actual infrastructure and application paths require explicit opt-in and prepared resources.
- The prepared laboratory has a qualified application cohort. Complete acceptance including a clean cold start remains NOT RUN.

</details>

<details>
<summary><strong>References — implementation and verification</strong></summary>

- [Local selections](testing/ATF_Testing_Guide.md)
- [Eventuate suites](../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites)
- [Application closure](feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01)

</details>

## Evidence layers

| Layer | Observation and limit | Application acceptance |
|---|---|---|
| Unit | Pure local policy, without mandatory Extent lifecycle | No external acceptance |
| MOCK component | Finite API/message fixtures, independent expected values and recorded assertions | Deterministic contract only |
| Embedded SQL component | H2 with independent JDBC witness and transaction effects | Fixture schema only |
| Infrastructure integration | Real Kafka positions and synthetic MySQL effects with separate historical receipts | Infrastructure path only |
| Application saga | NOT RUN | Complete acceptance includes the unresolved cold-start criterion |
| Prepared laboratory saga | Qualified | Actual HTTP, Kafka and SQL agree for three cases individually and by suite in both renderers |

## Execution and ownership

- Run affected classes individually and through their declared primary suite. Component/E2E artifacts retain evaluated comparisons, original failures and expandable evidence; unit tests have a distinct obligation.
- Capture Kafka end offsets before dispatch. One POST per mutation; only bounded reads converge under the existing deadline. SQL witnesses never reuse the writer's connection or rerun SELECT for rendering.
- Use owned data and explicit opt-in for real infrastructure. Keep foreign containers and the running engine intact; a memory refusal is not application success.
- Inspect both Extent/fallback for the adopted consumer profile. Producer native qualification does not replace J2 acceptance or certify a complete saga.

## Closure and limits

[Eventuate criteria](feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) define readiness, schema, cleanup and the approval/credit-refusal/unknown-customer proof. [SQL criteria](feedback/runtime/ATF_SQL_Feedback.md) retain raw-to-domain fidelity and adopted-driver negatives.

Read the [qualified prepared cohort](reporting/ATF_Publication_Gate.md#validated-cohort) for the actual evidence and the [Eventuate criterion](feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) for the cold-start work.

[Documentation index](README.md) · [Native governance](../atf-tests/README.md)
