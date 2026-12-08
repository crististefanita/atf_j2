# ATF J2 — Eventuate, messaging and SQL evidence

ATF J2 is a Java 21/Maven consumer for testing Eventuate API and messaging contracts. Deterministic fixtures and independent JDBC reads support auditable component results; explicit opt-in selects the prepared LIVE paths.

## At a glance

- Application code owns expected results, correlation and the final verdict.
- Core, Reporting, Console, Mock, Test Kit and Governance Kit are published libraries maintained by J0.
- Native results and original Extent/fallback HTML are separate evidence. Historical infrastructure runs do not establish current saga acceptance.

## Local modules

The [root POM](pom.xml) declares five local modules.

| Module | Owns | Boundary |
|---|---|---|
| [atf-sql](atf-sql/README.md) | Bounded JDBC execution and immutable observations | Driver and expected business values belong to the consumer. |
| [atf-validation](atf-validation/README.md) | Reusable response and schema validation | Application contracts remain in Eventuate. |
| [atf-setup](atf-setup/README.md) | Explicit PowerShell provisioning and diagnostics | Maven never starts or stops the laboratory. |
| [atf-test-eventuate](atf-test-eventuate/README.md) | Eventuate scenarios, transport adapters and evidence | MOCK, embedded and LIVE observations retain distinct provenance. |
| [atf-tests](atf-tests/README.md) | J2 policies and native governance wrappers | Shared documentation algorithms execute from Governance Kit. |

## Evidence flow

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["Evidence contract"]
        direction TB
    Expected["Case expectations"] -->|define required values| Audit["Recorded comparisons"]
    Input["MOCK or explicit LIVE"] -->|produces observations| Facts["Captured facts"]
    Facts -->|supplies actual values| Audit
    Audit -->|projects evaluated results| Report["Extent / fallback"]
    end
```

<details>
<summary><strong>Legend — facts and independent expectations</strong></summary>

- The case owns expected values. Transport and JDBC adapters supply observations; their response must not become its own expected result.
- Recorded comparisons evaluate complete values once. Reporting projects their result and preserves the original cause.
- The arrows describe evidence flow, rather than Maven dependencies. MOCK, H2 and application LIVE retain separate provenance.

</details>

<details>
<summary><strong>References — implementation and verification</strong></summary>

- [Application composition](atf-test-eventuate/src/main/java/atf/eventuate/reporting/ComponentReportRun.java)
- [SQL execution](atf-sql/src/main/java/atf/sql/execution/SqlExecutor.java)
- [Evidence review](docs/governance/ATF_Evidence_Review.md)

</details>

## Configuration and libraries

| Location | Role |
|---|---|
| [config/atf.yaml](config/atf.yaml) | API, validation, console and report settings; discovery works from a module or the project root. |
| [lib](lib/README.md) | Physical JAR/POM pairs, integration guides and the current provenance manifest. |
| [config/provenance](config/provenance/README.md) | Immutable historical source-import identity; it is not the current reactor inventory. |
| [Workspace rules](docs/execution/ATF_Workspace_Rules.md) | Staging, concurrent changes and source delivery. |

## Build and verification

Run agent builds from a fresh owned Git staging directory in TMP.

```powershell
mvn -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateComponentSuite,EventuateSqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

The component commands use fixtures and H2; they do not activate the LIVE laboratory. [Testing](docs/testing/ATF_Testing_Guide.md) identifies selections and their limits.

## Maintained documentation

[Documentation](docs/README.md) groups contracts by responsibility. [Feedback](docs/feedback/README.md) retains open criteria; original runs and release receipts stay outside maintained guides.

[Canonical testing strategy](docs/ATF_TestingStrategy.md) separates deterministic, infrastructure and application acceptance.
