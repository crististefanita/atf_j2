# Eventuate evidence catalog

## At a glance

An evidence cohort groups independently identified native selections against the same source. Keep a portable index of qualified original reports and retain the complete execution dossier in an external workspace.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Run["Native selection · run UUID"] -->|retains| Private["External execution dossier"]
    Private -->|feeds| Gate["Same-run qualification"]
    Private -->|supports| Review["Browser review"]
    Gate -->|qualifies| Catalog["Accepted cohort index"]
    Review -->|records| Catalog
    Catalog -->|indexes| Pair["Original HTML and public receipt"]
```

<details>
<summary><strong>Legend — qualification and retention</strong></summary>

- The cohort identifies the tested revision, authored-byte seal, selection and renderer. Each execution has its own UUID.
- The private dossier keeps original Surefire XML, process logs, raw facts, manifests, viewport captures and review notes.
- Each public pair uses relative paths. Opening a retained report establishes historical evidence for that run.

</details>

| Record | Content | Admission |
|---|---|---|
| Application cohort | Approval, insufficient credit, unknown customer and the suite in Extent and fallback | Qualified native tests, correlated real application effects and inspected report surfaces |
| Controlled negatives | Exact failed selections, dispatch counts, original cause and cleanup outcome | Private proof of refusal or cleanup |
| Component regressions | Fixture cases and artifact mutations | Separate scope and provenance |
| Public pair | report.html and receipt.json per selection and renderer | Gate accepted, byte-identical copy verified |

Keep the latest accepted cohort index alongside its public pairs. Record the tested revision, source seal, review scope and exact selection for each link.

- Retain original failures in the private dossier and explain their acceptance impact in feedback.
- Keep an incomplete batch in candidate status.

[Publication gate](../reporting/ATF_Publication_Gate.md) · [Native selections](ATF_Eventuate_Testing.md) · [Application acceptance](../feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01)
