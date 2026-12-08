# ATF J2 documentation

## At a glance

Use source, configuration and published library pairs to understand the current system. Use original receipts to establish what a particular run proved.

~~~mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Question["Reader question"] -->|trace ownership| Architecture["Architecture and execution"]
    Question -->|qualify outcomes| Evidence["Testing and reporting"]
    Question -->|inspect captured evidence| Review["LangGraph and native review"]
~~~

<details>
<summary><strong>Legend — reading routes</strong></summary>

- Arrows connect a question to a guide.
- LangGraph review checks captured MOCK evidence. JUnit and Surefire own the native outcome.

</details>

<details>
<summary><strong>References — documentation owners</strong></summary>

- [Architecture contract](architecture/ATF_Architecture.md)
- [Testing contracts](testing/README.md)
- [Evidence review contract](governance/ATF_Evidence_Review.md)

</details>

| Responsibility | Entry point |
|---|---|
| Module boundaries and application composition | [Architecture](architecture/ATF_Architecture.md) · [scope](architecture/ATF_J2_Scope.md) · [Core consumer](architecture/ATF_Core_Consumer.md) |
| Isolated builds, configuration and laboratory ownership | [Execution](execution/README.md) · [workspace rules](execution/ATF_Workspace_Rules.md) · [setup](execution/ATF_Setup_Contract.md) |
| Shared library mechanisms and native J2 policy | [Governance](governance/README.md) · [library adoption](governance/ATF_Governance_Library.md) |
| Documentation, code and review conventions | [Practices](governance/practices/README.md) |
| Evidence, reporting ports and inspection | [Reporting](reporting/ATF_Reporting_Contract.md) · [publication gate](reporting/ATF_Publication_Gate.md) |
| Native selections and acceptance boundaries | [Strategy](ATF_TestingStrategy.md) · [testing commands](testing/ATF_Testing_Guide.md) · [Eventuate selections](testing/ATF_Eventuate_Testing.md) |
| Open, owned improvement criteria | [Feedback](feedback/README.md) |

## Choose a review path

| I need to | Start with | Confirm with |
|---|---|---|
| Verify a change locally | [Testing guide](testing/ATF_Testing_Guide.md) | [Strategy and proof boundaries](ATF_TestingStrategy.md) |
| Follow a LIVE order across services | [LIVE integration](testing/ATF_Eventuate_Integration.md) | [Native selections](testing/ATF_Eventuate_Testing.md) |
| Audit or publish an original report | [Reporting contract](reporting/ATF_Reporting_Contract.md) | [Same-run qualification](reporting/ATF_Publication_Gate.md) |
| Find what a past run proved | [Evidence catalog](testing/ATF_Evidence_Catalog.md) | Original receipt and scope of that run |
| Resume a captured MOCK evidence review | [Evidence review and LangGraph](governance/ATF_Evidence_Review.md#local-langgraph-review-boundary) | [Pilot commands](../atf-tests/src/test/review/README.md) |

## Branch editions

The `main` branch contains the English edition. The `main_RO` branch contains the Romanian edition at the same paths. Review a change in both editions when it affects prose, diagram labels or reading order.

## Maintained locations

- [Workspace rules](execution/ATF_Workspace_Rules.md) belong under execution; no root AGENTS copy is maintained.
- [Library provenance](../lib/library-provenance.json) belongs beside the published pairs.
- [Source-import history](../config/provenance/README.md) retains the original byte identity separately from current source ownership.
- Package READMEs describe local responsibilities; project guides avoid duplicating class inventories or run journals.
