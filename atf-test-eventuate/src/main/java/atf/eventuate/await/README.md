# Eventuate order convergence

## At a glance

This package observes an order until it matches the case contract or the original budget expires. The caller supplies the read operation, clock and wait interval. The package returns ordered observations and emits one terminal snapshot for an admitted run.

| Investigating | Read first | Starting proof |
|---|---|---|
| A read got a fresh or excessive budget | [OrderAwaiter](OrderAwaiter.java) and [BoundedOrderReader](BoundedOrderReader.java) | [Bounded convergence tests](../../../../../test/java/atf/eventuate/tests/unit/live/BoundedConvergenceTest.java) |
| The final read or its timing disappeared | [OrderConvergenceSnapshot](OrderConvergenceSnapshot.java) and [OrderConvergenceFailure](OrderConvergenceFailure.java) | [Convergence evidence tests](../../../../../test/java/atf/eventuate/tests/unit/EventuateConvergenceEvidenceTest.java) |
| An expected outcome disagrees with a read | [OrderContract](../validation/OrderContract.java) | [Convergence component](../../../../../test/java/atf/eventuate/tests/component/EventuateConvergenceComponentTest.java) |

## What ends a wait

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":18,"padding":8}}}%%
flowchart LR
    subgraph Wait["One observation budget"]
        direction TB
        Budget["Remaining time"] -->|positive| Read["Read and retain"]
        Budget -->|expired| Deadline["Deadline reached"]
        Read -->|matches in time| Converged["Converged"]
        Read -->|budget expired| Deadline
        Read -->|mismatch in time| Pause["Bounded pause"]
        Pause -->|check elapsed| Budget
    end
```

<details>
<summary><strong>Legend — observations and the deadline</strong></summary>

- The loop repeats only a read. Each read receives remaining time, and each pause is capped by that same budget.
- The package retains a completed read before measuring its elapsed time. The value survives a later clock failure with unknown timing.
- A matching read must finish within budget. A clock, read or pause exception ends the loop and publishes the accepted prefix when possible.

</details>

<details>
<summary><strong>References — caller and captured projection</strong></summary>

- [LIVE deadline and caller](../live/LiveOrderScenario.java)
- [Terminal result types](OrderConvergenceSnapshot.java)
- [Eventuate report projection](../reporting/README.md)

</details>

## Interpret the terminal snapshot

| Termination | Native caller receives |
|---|---|
| CONVERGED | A converged result with ordered reads and elapsed time. |
| DEADLINE_REACHED | A nonconverged result and any completed reads. The LIVE caller decides how that outcome fails its scenario. |
| CLOCK_FAILURE, READ_FAILURE or PAUSE_FAILURE | The original exception with an attached terminal snapshot. A secondary capture error is suppressed. |
| Capture fails after a normal result | The publication exception carries that evaluated snapshot. The read is never repeated to repair reporting. |

[Report acceptance](../../../../../test/java/atf/eventuate/tests/support/acceptance/ConvergenceEvidenceReportAcceptance.java) checks the projected history. [LIVE HTTP feedback](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-convergence-contract-86) tracks the remaining real-transport proof.
