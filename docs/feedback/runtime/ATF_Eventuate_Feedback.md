# Eventuate — remaining acceptance criteria

## At a glance

The [module guide](../../../atf-test-eventuate/README.md) defines Kafka observation, bounded HTTP reads, terminal convergence and the independent SQL witness. The prepared laboratory has a qualified [evidence cohort](../../testing/ATF_Evidence_Catalog.md). Cold readiness still has a separate acceptance criterion.

<a id="evt-local-01"></a>

## EVT-LOCAL-01

**Priority: 90/100. Owner: J2 application readiness.** The prepared laboratory passed the [publication cohort](../../reporting/ATF_Publication_Gate.md#validated-cohort). Initial business response latency remains open.

| Real observation | Result |
|---|---|
| Health and CDC leader | Ready in the reduced lab |
| First customer POST | Client expired at two seconds, server completed after about 5.4 seconds |
| Customer cleanup | Exact late customer verified absent after reconciliation, with zero POSTs |
| First order POST | Eight checks passed, one order POST expired, independent SQL later observed APPROVED and one reservation |
| Order reconciliation | Exact customer, order and reservation removed. Independent readback reports zero; original FAIL retained |
| Prepared lab | 8/8 native selections passed same-run qualification, including verified cleanup per admitted case |
| Closed health endpoint | 2/2 renderer suites proved zero business POSTs for all three cases |
| After-witness failure | 2/2 renderer suites preserved native FAIL and verified committed cleanup |

- Measure first-request initialization for both application services. Verify Kafka consumer assignments and refusal when a required topic is absent.
- Use read-only qualification and the existing deadlines. Keep the cold-start proof separate from the prepared-laboratory cohort.

**Remaining closure:** demonstrate a clean cold-start application run within the existing deadlines. Observe both initial business responses and the app consumer assignments after read-only readiness. Retain the prepared cohort as qualified historical proof.

<a id="evt-idempotency-02"></a>

## EVT-IDEMPOTENCY-02

**Priority: 88/100. Owner: J2 application acceptance; depends on EVT-LOCAL-01.** Distinguish duplicate delivery with the same message ID, a new business operation and a repeated POST.

- Demonstrate two deliveries and one SQL effect, coherent credit reservation and the upstream CQRS projection.
- Include concurrent credit and CDC recovery with independent witnesses; qualify the exact upstream variant before reporting an upstream defect.
- Keep H2 regressions while avoiding claims that a fixture UNIQUE constraint proves upstream deduplication.

**Closure:** nominal, duplicate and failed real effects have correlated reports and independent oracles. No mutation replay or relaxed expectations.

<a id="evt-convergence-contract-86"></a>

## EVT-CONVERGENCE-CONTRACT-86

**Priority: 84/100. Owner: J2 LIVE HTTP adapter.** The [convergence package](../../../atf-test-eventuate/src/main/java/atf/eventuate/await/README.md) records bounded reads and terminal snapshots, with controlled proofs for time propagation and cause preservation. Real network cancellation remains unverified by those controls.

**Required proof**

- Exercise slow or blocked HTTP individually and through a suite. Assert the existing deadline, cancellation outcome, terminal history and original cause.
- Verify that an absent response stays absent and an uncertain server outcome stays explicit after cancellation. Check zero replay of a dispatched POST.

<a id="evt-console-path-79"></a>

## EVT-CONSOLE-PATH-79

**Priority: 79/100. Owner: J2 JUnit adapter.** The [report owner guide](../../../atf-test-eventuate/src/main/java/atf/eventuate/reporting/README.md#console-path) documents the current emission point. The adapter checks the class annotation policy and prints directly after close, with no global Console enablement check at that point.

Route publication through existing Console policy while preserving the explicit AtfReportPath opt-in. Avoid another formatter, switch or module. Prove enabled/disabled, opt-in on/off, individual/suite scope, spaces in paths and publication failure.

- **Closure:**
- disabled emits nothing; enabled emits one absolute path only after successful publication.
- Primitive Console qualification alone does not close the caller bypass.

<a id="evt-kafka-capture-121"></a>

## EVT-KAFKA-CAPTURE-121

- **Priority: 84/100. Owner: J2 Kafka capture.**
- A controlled decoder call retained a 1,048,576-character key with a 106-character envelope.
- No broker was contacted.
- The 65,536-character value check and Kafka fetch settings do not bound every retained field or aggregate ATF evidence.

Define explicit units and limits for keys, envelope fields and aggregate retention. Refuse an over-budget event before retaining it, keeping the accepted prefix, broker coordinates and omission/failure reason. Prove boundaries, many individually valid events, multibyte text and failed publication with the original exception primary.

- **Closure:**
- pure contracts and consumer artifact acceptance establish bounded, truthfully incomplete evidence.
- Never label a truncated prefix COMPLETE or silently discard foreign records.
- Client buffering and ATF retention remain separate budgets.

<details>
<summary><strong>Technical control for the terminal report oracle</strong></summary>

```yaml
testChanges:
  - id: J2-TERMINAL-FALLBACK-ORACLE-EN
    status: ACTIVE
    base: 4f24bd58f8211f86732218b9a80b1c87d19cf01c
    expires: 2027-01-05
    reason: Bind assertion verdicts to their visible fallback summary after the library markup change.
    proof: mvn -B -ntp -pl atf-test-eventuate -am -Dtest=EventuateTerminalEvidenceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/support/acceptance/TerminalArtifactAudit.java
  - id: J2-TERMINAL-FALLBACK-ORACLE-RO
    status: ACTIVE
    base: f77443e2c47978268e7c29989b311df85f64e27d
    expires: 2027-01-05
    reason: Bind assertion verdicts to their visible fallback summary after the library markup change.
    proof: mvn -B -ntp -pl atf-test-eventuate -am -Dtest=EventuateTerminalEvidenceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/support/acceptance/TerminalArtifactAudit.java
```

</details>

<details>
<summary><strong>Active review · Governance Kit adoption</strong></summary>

```yaml
testChanges:
  - id: J2-GOVERNANCE-G20-EN
    status: ACTIVE
    base: d5df61c6228ab815ff43d7c38b9ab5cd340bca6c
    expires: 2026-12-30
    reason: Bind the qualified Governance Kit pair and keep the independent Reporting source allowlist exact.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryIntegrityTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-tests/src/test/java/atf/j2/governance/J2DeploymentGovernanceTest.java
      - pom.xml
  - id: J2-GOVERNANCE-G20-RO
    status: ACTIVE
    base: 149dbfdacaf3afc5c1745e7791c2aca1e87a1c44
    expires: 2026-12-30
    reason: Bind the qualified Governance Kit pair and keep the independent Reporting source allowlist exact.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryIntegrityTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-tests/src/test/java/atf/j2/governance/J2DeploymentGovernanceTest.java
      - pom.xml
```

</details>
