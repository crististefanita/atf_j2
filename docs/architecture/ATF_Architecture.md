# ATF J2 architecture

## At a glance

The reactor declares exactly 5 local modules. Eventuate composes independent observations with application-owned expectations; the published platform supplies reusable mechanisms.

| Boundary | Owner | Verification |
|---|---|---|
| Bounded JDBC execution and immutable observations | [atf-sql](../../atf-sql/README.md) | Native module tests and explicit J2 reactor policy |
| Reusable response and schema validation | [atf-validation](../../atf-validation/README.md) | Native module tests and explicit J2 reactor policy |
| Explicit PowerShell provisioning and diagnostics | [atf-setup](../../atf-setup/README.md) | Native module tests and explicit J2 reactor policy |
| Eventuate scenarios, transport adapters and evidence | [atf-test-eventuate](../../atf-test-eventuate/README.md) | Native module tests and explicit J2 reactor policy |
| J2 policies and native governance wrappers | [atf-tests](../../atf-tests/README.md) | Native module tests and explicit J2 reactor policy |

## Runtime and evidence

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    subgraph Boundary["Data flow"]
        direction TB
    HTTP["HTTP observation"] -->|correlates with| Case["Eventuate case"]
    Kafka["Kafka positions"] -->|correlate with| Case
    SQL["Independent JDBC"] -->|supplies effects| Case
    Case -->|evaluates| Kit["Recorded comparisons"]
    Kit -->|projects through| Ports["Reporting ports"]
    end
```

<details>
<summary><strong>Legend — ownership and evidence</strong></summary>

- Application adapters retain correlation, expected values and read/mutation policy.
- SQL owns bounded JDBC execution; the application mapper owns its schema.
- Fixtures, synthetic infrastructure traffic and application LIVE evidence remain distinguishable.

</details>

<details>
<summary><strong>References — contract sources</strong></summary>

[Eventuate ownership](../../atf-test-eventuate/README.md) · [SQL ownership](../../atf-sql/README.md) · [Library boundary](../../lib/README.md).

</details>

## Eventuate dependency direction

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    Eventuate["Eventuate main"] -->|HTTP and configuration| Core["Core JAR"]
    Eventuate -->|finite transport| Mock["Mock JAR"]
    Eventuate -->|public publication ports| Reporting["Reporting JAR"]
    Eventuate -->|independent JDBC reads| SQL["SQL module"]
    Eventuate -.->|test-scoped validation| Validation["Validation module"]
    Eventuate -.->|test-scoped audit lifecycle| Kit["Test Kit JAR"]
```

<details>
<summary><strong>Legend — main and test dependencies</strong></summary>

- Solid arrows are direct main dependencies of Eventuate. Dashed arrows are its test-scoped dependencies; the drawing does not introduce a dependency between the destination nodes.
- Eventuate owns application schema and expectations. SQL main uses the JDK, while its driver and report support stay with the caller or native tests.
- The separate Tests module invokes Governance Kit in test scope. Setup remains an explicit POM/script module without a Maven provisioning hook.

</details>

<details>
<summary><strong>References — implementation and verification</strong></summary>

- [Eventuate POM](../../atf-test-eventuate/pom.xml)
- [SQL POM](../../atf-sql/pom.xml)
- [Tests POM](../../atf-tests/pom.xml)

</details>

## Dependency scopes

- SQL main uses the JDK; H2 and reporting support are test-scoped.
- Eventuate main composes Core, Mock, Reporting, SQL and Kafka. MySQL is a runtime driver; native fixtures and JUnit remain test-scoped.
- Governance Kit is test-scoped in atf-tests. J2 keeps its own required modules, inventories, cases and acceptance decisions.
- Setup has POM packaging and explicit scripts, with no Maven provisioning hook.

<details>
<summary><strong>Excluded consumer modules</strong></summary>

| Consumer | `compile` | `test` |
|---|---|---|
| Shop | absent | absent |
| AutoEx | absent | absent |

J2 has no browser module or Playwright dependency. Browser inspection of generated HTML is an external review activity.

</details>

## Current identity

[POM](../../pom.xml), [binary provenance](../../lib/library-provenance.json) and [scope](ATF_J2_Scope.md) are the authoritative inventories. Historical source-copy hashes are retained separately in [config/provenance](../../config/provenance/README.md).

## Application and publication context

| Question | Read first |
|---|---|
| What must be ready before a business POST? | [LIVE composition](../../atf-test-eventuate/src/main/java/atf/eventuate/live/README.md) and its read-only precondition inventory |
| Who may remove test data? | [Owned JDBC cleanup](../../atf-test-eventuate/src/main/java/atf/eventuate/live/cleanup/JdbcOwnedCleanup.java), after correlated terminal effects |
| Where are application expectations authored? | [LIVE case checks](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/e2e/support/LiveOrderChecks.java) and independent test-side publication profiles |
| How are native XML and HTML bound? | [Consumer publication gate](../reporting/ATF_Publication_Gate.md), private receipts and whitelisted copy readback |
| How are accepted reports and private evidence retained? | [Evidence catalog](../testing/ATF_Evidence_Catalog.md), with one identity per selection and renderer |
| How does a VM run against internal services? | [Explicit setup and sealed runtime](../../atf-setup/README_Eventuate.md), without changing the engine or replaying a mutation |

The production LIVE factory opens real clients only. Controlled ports and deliberate real-lab failures remain explicit test-side contracts with distinct evidence provenance.
