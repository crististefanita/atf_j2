# Eventuate report projection

## At a glance

This package projects captured invocation evidence into the selected Reporting renderer. The JUnit adapter supplies phase outcomes and Test Kit comparisons. J0 supplies the renderer through the published binary.

| Investigating | Read first | Starting proof |
|---|---|---|
| Report ownership, closure or path | [ComponentReportRun](ComponentReportRun.java) and the [JUnit adapter](../../../../../test/java/atf/eventuate/tests/support/EventuateComponentExtension.java) | [Eventuate report acceptance](../../../../../test/java/atf/eventuate/tests/support/acceptance/EventuateReportAcceptance.java) |
| Missing HTTP response or convergence history | [API publisher](ApiEvidencePublisher.java) and [convergence publisher](ConvergenceEvidencePublisher.java) | [Terminal evidence acceptance](../../../../../test/java/atf/eventuate/tests/support/acceptance/TerminalEvidenceReportAcceptance.java) and [convergence acceptance](../../../../../test/java/atf/eventuate/tests/support/acceptance/ConvergenceEvidenceReportAcceptance.java) |
| Embedded SQL or LIVE witness omitted | [Embedded publisher](SqlEvidencePublisher.java) and [LIVE publisher](LiveEvidencePublisher.java) | [SQL evidence acceptance](../../../../../test/java/atf/eventuate/tests/support/acceptance/sql/SqlEvidenceReportAcceptance.java) and [LIVE artifact profiles](../../../../../test/java/atf/eventuate/tests/support/publication/LiveExpectedProfiles.java) |
| HTML exists but the same-run gate refused it | [RunAudit](../publication/RunAudit.java) and the [publication package](../publication/README.md) | [Publication gate contracts](../../../../../test/java/atf/eventuate/tests/unit/publication/PublicationGateContractTest.java) |

<a id="run-and-invocation-lifecycle"></a>

## Run and invocation lifecycle

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":18,"padding":8}}}%%
flowchart LR
    subgraph Owner["One class or suite owner"]
        direction TB
        Result["Phase facts and comparisons"] -->|project each invocation| Session["Serial report session"]
        Session -->|flush on owner close| HTML["Original HTML"]
        HTML -->|hash closed file| Receipt["Private run receipt"]
    end
```

<details>
<summary><strong>Legend — captured evidence and report closure</strong></summary>

- The test adapter supplies fresh setup, body and teardown results for each invocation. The selected owner keeps one serial report session.
- The package records captured facts and renders the evaluated comparisons. JUnit owns the invocation outcome, and report closure is checked separately.
- Session close precedes file validation and the private sidecar. The qualification gate later checks the original artifacts against independent expectations.

</details>

<details>
<summary><strong>References — lifecycle and ownership</strong></summary>

- [Consumer renderer ports and display contract](../../../../../../../docs/reporting/ATF_Reporting_Consumer.md)
- [Same-run qualification](../../../../../../../docs/reporting/ATF_Publication_Gate.md)
- [Native selectors](../../../../../../../docs/testing/ATF_Eventuate_Testing.md)

</details>

<a id="find-the-evidence-in-a-report"></a>

## Find the evidence in a report

| Evidence | Projection |
|---|---|
| HTTP | Completed or terminal exchange, actual response availability and provenance |
| Order convergence | Declared order and state, ordered history, terminal reason and available timing |
| SQL and Kafka | Embedded or LIVE observations retain their provenance. Dedicated SQL query/result sections remain a [J0 adoption criterion](../../../../../../../docs/feedback/libraries/ATF_Reporting_Consumer_Feedback.md#report-sql-steps-116). |
| Comparisons and failure | Standard collapsible assertions, a phase outcome and an execution diagnostic for a failure outside recorded comparisons |

Inspect exact populations, disclosures, table columns, final rows, keyboard and Fails navigation in both renderers after changes to this projection. [Display and inspection](../../../../../../../docs/reporting/ATF_Reporting_Display_Contract.md) owns the shared budgets and review criteria.

<a id="console-path"></a>

## Console path

The JUnit owner emits the absolute ATF_REPORT_PATH after report close when its selected annotation policy enables it. [Console integration feedback](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-console-path-79) tracks the caller's separate global-disable gap.
