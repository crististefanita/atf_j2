# Governance library and J2 policy

## At a glance

The published Governance Kit owns reusable documentation and Maven rules. Native J2 wrappers retain local selection, project policy, negative inputs and acceptance.

| Layer | Shared mechanism | Local responsibility |
|---|---|---|
| Documentation | Style, prose, diagrams, structure, anchors and links | Language, inventory and maintained locations |
| Maven compatibility | Exact admitted version substitutions | Qualified owner/dependency tuples |
| Identity | Loaded archive identity | Selected pair, hashes and source seal |
| Acceptance | Actionable diagnostics | Native verdict and required rule coverage |

## Verification flow

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Policy["J2 profile"] -->|configures| Kit["Governance Kit JAR"]
    Sources["Explicit inventory"] -->|supplies| Kit
    Kit -->|returns| Findings["Diagnostics"]
    Findings -->|checked by| Native["Native wrappers"]
```

<details>
<summary><strong>Legend — ownership and evidence</strong></summary>

- The library owns algorithms and remediation vocabulary.
- J2 owns inventory, exclusions, required checks and native verdicts.
- Producer qualification is retained separately from consumer execution.

</details>

<details>
<summary><strong>References — contract sources</strong></summary>

[Published guide](../../lib/README.Governance.md) · [Native selection](../../atf-tests/README.md) · [Policy](../../config/atf-governance-policy.json).

</details>

## Admission

- Require a physical JAR/POM pair, its declared coordinate and recorded hashes.
- Verify the actual loaded class origin; do not satisfy a binary test by loading producer classes.
- Reject a missing mandatory inventory or wrapper. A producer's native count is not local execution evidence.
- Keep bad and repaired fixtures, including configuration relocation and exact compatibility tuples.

## Local structure

Runtime configuration belongs in config; library provenance belongs in lib. Source-import history remains in config/provenance with its original byte hash and explicit historical role.

[Workspace rules](../execution/ATF_Workspace_Rules.md) are maintained under docs, with no root AGENTS copy. [Open documentation criteria](../feedback/quality/ATF_Documentation_Feedback.md) remain distinct from established contracts.

[Evidence review](ATF_Evidence_Review.md) separates library findings, native verdicts and the local LangGraph pilot.

## Trace a rule to the active owner

| Review question | Source of truth |
|---|---|
| Which implementation is loaded? | [Root POM](../../pom.xml), [binary provenance](../../lib/library-provenance.json) and the [adoption test](../../atf-tests/src/test/java/atf/libraries/governance/GovernanceLibraryAdoptionTest.java) |
| What counts as a governed document? | [Native discovery and profile](../../atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationGovernanceSupport.java). It includes package READMEs and Markdown under declared module docs directories. |
| Who checks that claims match J2? | [Local layout and version tests](../../atf-tests/src/test/java/atf/j2/governance/J2DocumentationGovernanceTest.java) and [diagram contract tests](../../atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/J2DiagramContractTest.java) |
| Where does a portable rule defect belong? | J0's library and producer regressions. J2 records the observed consumer failure and verifies the selected replacement pair. |
