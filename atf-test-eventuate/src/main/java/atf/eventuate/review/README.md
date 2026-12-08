# Captured Eventuate evidence review

## At a glance

This package reads original evidence. The caller supplies independent case expectations; the review does not invoke a test body, dispatch an HTTP request or query a database.

| Boundary | Owner |
|---|---|
| [CapturedEvidenceReview](CapturedEvidenceReview.java) | Bounded original-file admission, hash verification and native/profile agreement |
| Native case/profile selection | [Test adapter](../../../../../../../atf-test-eventuate/src/test/java/atf/eventuate/tests/support/review/NativeReviewCommand.java) |
| Graph and checkpoint protocol | [Local pilot](../../../../../../../atf-tests/src/test/review/README.md) |

## One captured run, separate facts

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8}}}%%
flowchart LR
    subgraph Boundary["Captured bundle"]
        direction TB
    Original["Original HTML and XML"] -->|verify exact bytes| Identity["Captured identity"]
    Case["Independent case profile"] -->|defines expected population| Check["Native and artifact check"]
    Identity -->|supplies observed facts| Check
    Check -->|scoped agreement or refusal| Result["Review result"]
    end
```

<details>
<summary><strong>Legend — captured outcome and review verdict</strong></summary>

- The bundle names bounded regular files with normalized local paths and exact SHA-256 values. Duplicate/trailing JSON, escaping paths and mismatched hashes are refused.
- Original JUnit class/method identities, skipped cases and failure counts are checked independently of the HTML. The case-owned Reporting profile validates the expected scenarios and comparison population.
- An intended failing invocation remains a native failure even when its captured negative contract is accepted. Scope is CAPTURED_EVIDENCE_ONLY, rather than a new application PASS.

</details>

<details>
<summary><strong>References — implementation and public ports</strong></summary>

- [Original-file and XML checks](CapturedEvidenceReview.java)
- [Reporting public profile contract](../../../../../../../lib/README.Reporting.md)
- [Checkpoint and operator review](../../../../../../../docs/governance/ATF_Evidence_Review.md)

</details>

## Admission checks

| Input | Admitted evidence |
|---|---|
| bundle.json | Up to 64 KiB. Expected case, renderer and probe, with relative artifact names and hashes. |
| Original XML | Up to 8 MiB per file. Exact selected case identities and declared outcomes. Skips, unexpected failures, DTDs and external entity resolution are refused. |
| Original HTML | Up to 64 MiB. Must match the case-owned artifact profile and recorded hash. |
| Selection | API, convergence, message and their MOCK suite. SQL and LIVE use their own acceptance paths. |

The CLI returns BLOCKED for refused input. The graph keeps native refusal distinct from checkpoint and result-file errors. Original artifacts retain their native outcomes.

The [canonical strategy](../../../../../../../docs/ATF_TestingStrategy.md) owns the distinction between fixture evidence, infrastructure proof and actual application acceptance.
