# Eventuate evidence publication gate

## At a glance

A qualified run binds original Surefire XML, captured facts and Extent/fallback HTML to one pre-dispatch identity. The gate is a J2 consumer; it does not change the selected Reporting library or reevaluate a business operation.

## Evidence authority

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8}}}%%
flowchart LR
    subgraph Boundary["One native selection"]
        direction TB
        Identity["UUID, source and profile"] -->|fixed before launch| Native["Original Surefire XML"]
        Identity -->|same invocation identity| Facts["Private captured facts"]
        Facts -->|project then close| HTML["Original Extent or fallback"]
        Native -->|exact cases and outcomes| Gate["Read-only qualification"]
        HTML -->|independent artifact profile| Gate
        Facts -->|independent application correlation| Gate
        Gate -->|READY only| Public["Whitelisted copy and readback"]
    end
```

<details>
<summary><strong>Legend — identity and publication</strong></summary>

- Identity includes the actual Git revision, authored-byte seal, exact selection, renderer and runtime profile. A revision alone does not identify dirty source.
- Native outcome, report audit, application acceptance and publication are distinct verdicts. A controlled failure cannot become a passing application case.
- Public delivery rechecks qualified hashes before copying and verifies the copy afterward. This is a local publication boundary, not a claim that GitHub has received the files.

</details>

<details>
<summary><strong>References — implementation and contracts</strong></summary>

- [Consumer gate](../../atf-test-eventuate/src/main/java/atf/eventuate/publication/README.md)
- [Native command and independent expectations](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/support/publication/EventuatePublicationCommand.java)
- [Component contracts](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/publication/PublicationGateContractTest.java)
- [Reporting ownership](ATF_Reporting_Consumer.md)

</details>

## Private run inputs

| File | Meaning |
|---|---|
| run.json | Identity fixed before native dispatch |
| source-inputs.json and profile.json | Byte-bound source inventory and nonsecret selected profile |
| execution.json and maven.log | Actual process outcome, source-stability result and original log hash |
| native/TEST-*.xml | Exact original selected cases; no reconstructed XML |
| reports/*.html | Original renderer output carrying the public run tag |
| reports/*.html.run.json | Private invocation facts and original HTML hash after flush |
| publication-gate.json | Separate native, report, application and publication decisions |

Qualified wrappers require a fresh external output directory and an owned TMP checkout. The remote wrapper executes Surefire on the reviewed application network using a sealed compiled runtime; it never starts or stops the engine.

[Review-EventuateSelection](../../atf-setup/Review-EventuateSelection.ps1) reads a completed remote selection. Supply its Selection, RuntimeDirectory and OriginalRunDirectory. Omit PublicDirectory for qualification only or supply a fresh destination for a qualified copy.

## Read the gate's decisions

| Decision | What qualifies | When the gate refuses |
|---|---|---|
| Native outcome | Original XML, exact selected cases and successful process | Missing or duplicated XML/cases, skips, contradictory totals, failed exit or mismatched run |
| Report audit | Original HTML passes the independent artifact profile, which supplies the expected comparisons. | Missing HTML or absent required comparisons |
| Application | Ready LIVE profile, real HTTP dispatch counts, correlated Kafka, independent SQL and committed owned-data cleanup | Synthetic evidence, a failed execution or missing witnesses. An unready run with zero POSTs is NOT_RUN. |
| Publication | Required decisions pass. HTML, sidecar and native evidence carry the same run identity and match their hashes. | Failed proof, wrong run tag, missing sidecar, changed bytes or public HTML with private paths, addresses or credentials |

A conformant failure report can pass artifact inspection while its native result stays FAIL and publication stays BLOCKED. Keep the originals in the private dossier when publication is refused.

## Public dossier and visual review

[PublicDossier](../../atf-test-eventuate/src/main/java/atf/eventuate/publication/PublicDossier.java) copies only report.html and receipt.json. The receipt exposes scoped identities, counters, verdicts and native/HTML hashes; it excludes full Surefire properties and JVM/environment paths.

- Inspect disclosures, columns, final rows, scrolling, keyboard and case navigation in both renderers.
- Record the qualified cohort and review scope in the [evidence catalog](../testing/ATF_Evidence_Catalog.md). Retain the original execution dossier externally.

<a id="validated-cohort"></a>

## Validated cohort

The prepared Eventuate cohort dated 2026-12-07 qualified eight original HTML and receipt pairs. Each of the three application scenarios passed individually and in the suite for both renderers.

- Both suite reports exposed all 96 comparisons at 840 and 1440 pixels. The final rows were reachable and Enter toggled a focused assertion disclosure.
- Independent refusal probes covered missing or inconsistent native results, another run's HTML, absent comparisons, private metadata and synthetic application claims.
- The original timeout and controlled failures retain their native FAIL and private evidence. The [runtime feedback](../feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) tracks cold readiness.
- The unavailable-order endpoint produced zero business POSTs in all six suite invocations. Six deliberate failures after terminal SQL and Kafka capture preserved the original exception and confirmed committed cleanup.

The [evidence catalog](../testing/ATF_Evidence_Catalog.md) describes the external cohort index and retention rules. Its source seal identifies the actual execution input; the corrected review profile was applied to the same original artifacts without redispatch.
