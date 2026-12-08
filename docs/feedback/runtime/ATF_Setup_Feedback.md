# Setup — remaining infrastructure criteria

## At a glance

Remote Kafka and its external Java probe have historical individual/two-round evidence. [Setup](../../../atf-setup/README.md) owns the reusable contract; new execution needs fresh receipts. These open criteria do not reopen demonstrated provisioning as missing implementation.

<a id="setup-primary-failure-87"></a>

## SETUP-PRIMARY-FAILURE-87

- **Priority: 84/100. Owner: standalone KafkaExternalProbe and its PowerShell wrapper.**
- A controlled invalid bootstrap plus receipt destination that is an existing directory exposes AccessDeniedException from finally, replacing the original Kafka/configuration failure.
- A fresh destination retains KafkaException/FAIL and topicCreated=false.
- No broker mutation was executed in that counterexample.

- Separate execution from receipt saving.
- Preserve the first cause and attach save/close errors as secondary, keeping useful stderr when no receipt can be written.
- Prove primary-only, secondary-only and simultaneous failures through Java and PowerShell.
- Include Admin/Producer/Consumer close refusals as controlled contracts, rather than claiming they occurred on a real broker.

- **Closure:**
- nonzero exit and correct cause order remain observable even without a new receipt.
- The newer Write-AtfEventuateReceipt helper does not repair this older Java owner; reuse its demonstrated protocol without a second setup framework.

<a id="setup-remote-transport-84"></a>

## SETUP-REMOTE-TRANSPORT-84

**Priority: 80/100. Owner: physical-host recipe and operator acceptance.** The current lab API uses unauthenticated TCP. Guest reachability does not certify the physical firewall/portproxy source or persistence after restart.

Capture API service and :8888 forwarding as an explicit owned recipe with receipts; reconcile the operator-applied source before adopting it. Choose SSH or mTLS before expanding access. Prove restart recovery, foreign endpoint/connection refusal and unreachable service without changing engine or stopping foreign resources.

- **Closure:**
- the authorized route is reproducible after restart and refuses the wrong target or missing required authentication before resource operations.
- Preserve current API access until the replacement passes.

<a id="setup-probe-coverage-85"></a>

## SETUP-PROBE-COVERAGE-85

**Priority: 78/100. Owner: standalone Java probe.** KafkaExternalProbe is outside Maven source sets. PowerShell syntax/receipt components do not exercise all its Java branches.

Add pure metadata, acknowledgement, identity/position and receipt-failure contracts with an explicit pinned-dependency compilation command. Prove wrong host/port, missing ack and original-plus-publication failure without a broker.

**Closure:** pure probes and explicit compilation refuse each counterexample; a green Maven gate is not presented as automatic standalone-source coverage.

## SETUP-STAGE-RUNNER-86

**Priority: 76/100. Owner: PowerShell orchestration.** The three entry points duplicate stage iteration, logs and receipt writing with different NOT_RUN handling.

Extract one runner for explicit plans while leaving configuration/selection in each entry point. Installation, Kafka and Java probing retain their current owners. Prove failed first stage, later NOT_RUN and failed receipt saving with the original cause intact.

- **Closure:**
- local, remote Podman and remote Kafka share the protocol, with offline regressions and equivalent real acceptance.
- No implicit engine selection, hidden installation or larger timeout.

## SETUP-HOST-RECEIPT-127

**Priority 78/100.** The [offline Setup components](../../../atf-setup/tests/Test-SetupComponents.ps1) own this check.

| Observation | Evidence |
|---|---|
| Missing-VM check in two fresh TMP directories | The child process timed out under the five-second budget and the runner returned 124 on both attempts. |
| First attempt | No child receipt. The component masked the timeout with a missing-file error. |
| Second attempt | The child wrote a FAIL receipt with the correct missing-input diagnostic, but the runner still returned 124. |
| Direct collector invocation | Exit 1 and the expected missing-input receipt. |

Preserve the child exit, elapsed time and original logs before attempting to read its receipt.

**Closure:** verify missing-input refusal and receipt independently of startup timing. Exercise a controlled child timeout and ensure it exposes its process cause, including when a partial or absent receipt accompanies it. Keep the existing process budget.
