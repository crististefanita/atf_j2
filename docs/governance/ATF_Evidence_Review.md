# Evidence review and LangGraph integration

## At a glance

Choose the review path by the question the evidence can answer.

| Question | Authority |
|---|---|
| What does the implementation promise? | [Module and package atlas](../README.md) with source links |
| What happened in the selected test? | Original JUnit/Surefire outcome |
| Does a captured MOCK bundle meet its declared contract? | [Local LangGraph review](#local-langgraph-review-boundary) |
| Can this LIVE report enter the public cohort? | [Same-run qualification](../reporting/ATF_Publication_Gate.md) and rendered review |

| Runtime | Current evidence |
|---|---|
| J2 LangGraph runtime | LOCAL PILOT |
| Prepared application saga | [Qualified cohort](../reporting/ATF_Publication_Gate.md#validated-cohort) |
| Cold-start application acceptance | [Open](../feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) |

## Current evidence authority

~~~mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8}}}%%
flowchart LR
    subgraph Boundary["Evidence authority"]
        direction TB
    Context["Source and owner guides"] -->|inform interpretation| Review["Operator review"]
    Native["Original native outcome"] -->|compared with| Contract["Consumer artifact contract"]
    HTML["Original Extent / fallback"] -->|inspected against| Contract
    Contract -->|supplies scoped findings| Review
    end
~~~

<details>
<summary><strong>Legend — context, proof and acceptance</strong></summary>

- Context helps explain a case. A source excerpt or generated explanation does not create an execution result or replace an independent expectation.
- JUnit owns the original invocation outcome. J2 artifact profiles check captured facts and verdicts; rendering review complements those checks.
- A controlled FAIL may be the expected negative probe. Preserve both the failed invocation and the matrix's separate acceptance result.

</details>

<details>
<summary><strong>References — current J2 owners</strong></summary>

- [Canonical strategy](../ATF_TestingStrategy.md)
- [Eventuate artifact acceptance](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/support/acceptance/EventuateReportAcceptance.java)
- [SQL artifact acceptance](../../atf-sql/src/test/java/atf/sql/tests/support/acceptance/SqlReportAcceptance.java)
- [Reporting consumption](../reporting/ATF_Reporting_Consumer.md)

</details>

<a id="local-langgraph-review-boundary"></a>

## Local LangGraph review boundary

The pilot adapts J8's checkpoint pattern for captured Eventuate MOCK evidence. LangGraph sequences retrieval and verification. The local adapter saves the checkpoint and checks that the inputs are unchanged on resume.

~~~mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8}}}%%
flowchart LR
    subgraph Protocol["Captured MOCK evidence"]
        direction TB
        Inputs["Bound source and policy"] -->|retrieve excerpts| Cite["Exact citations"]
        Cite -->|pause before verify| State["Checkpoint"]
        State -->|same inputs| Verify["Native check"]
        State -->|changed inputs| Refuse["Refusal"]
        Verify -->|scoped PASS| Human["Human review queue"]
        Verify -->|native refusal| Refuse
    end
~~~

<details>
<summary><strong>Legend — local checkpoint protocol</strong></summary>

- The arrows show the review protocol, including the local adapter's input checks around the two LangGraph nodes.
- Pause exports the graph state to a file just before verification. Resume restores it in a new process only for the same input identity.
- The native check reads original HTML and XML against an independent profile. Scoped PASS queues that evidence for human review.

</details>

<details>
<summary><strong>References — persistence and local implementation</strong></summary>

- [LangGraph persistence](https://docs.langchain.com/oss/javascript/langgraph/persistence)
- [Local pilot commands and qualification](../../atf-tests/src/test/review/README.md)
- [Graph and checkpoint implementation](../../atf-tests/src/test/review/pilot.mjs)
- [Captured-evidence reader](../../atf-test-eventuate/src/main/java/atf/eventuate/review/README.md)
- [Library and consumer responsibilities](ATF_Governance_Library.md)

</details>

<a id="captured-evidence-adapter-contract"></a>

## Captured-evidence adapter contract

| Input | Required binding |
|---|---|
| Source | Git identity, authored-byte inventory including uncommitted changes, policy and query |
| Citations | Exact excerpts from the three documents in the [local policy](../../config/review-policy.json), with path, line range and hash |
| Selection | Class, method, profile, renderer and intended probe |
| Evidence | Original HTML and native XML with byte hashes |
| Runtime | Node, installed dependencies, pilot/lockfile, Java and the explicit native classpath |
| Checkpoint | Version, exact citations and pending node. A completed serial resume reads its retained result. |

<details>
<summary><strong>Limits — refusal, replay and recovery</strong></summary>

- Missing evidence, an empty required inventory or an incompatible identity or checkpoint causes refusal. A result-file conflict retains the original error.
- The adapter reads an existing bundle. Resume cannot rerun a component, dispatch HTTP or write to SQL/Kafka.
- Result reuse covers a serial resume with unchanged inputs. Concurrent resume or a crash during publication can repeat the read-only verification.

</details>

## Verification without an emulator

| Check | What it proves |
|---|---|
| J2 diagram/governance tests | Declared relationships, scopes, status and readable documentation policy |
| MOCK/H2 components | Their actual deterministic application and JDBC contracts |
| Pilot protocol components | Pause/resume, changed-input refusal, original cause and completed serial result reuse |
| Native adapter qualification | Original captured identity, intended native outcome and artifact profile agree |

Run the pilot locally with tracing disabled and the pinned dependencies in an owned external runtime. Its controlled protocol tests require no LLM, broker, emulator or production checkpoint service.

[Native qualification](../../atf-tests/src/test/review/README.md#native-qualification) requires the external descriptor and zero skips. Review PASS applies to the captured bundle, including its original FAIL for an expected negative. LIVE admission has its own gate.
