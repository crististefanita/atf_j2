# Isolated build and execution

## At a glance

The live checkout supplies current context. An owned TMP Git staging directory supplies build/test output and a reviewable source snapshot.

| Stage | Required action | Evidence |
|---|---|---|
| Capture | Record HEAD, dirty changes and per-file hashes | Existing work is retained. |
| Stage | Use the real Git base and copy current sources without generated output | No artificial commit is needed. |
| Verify | Run the affected native selection and required governance | Original outcomes and failures remain available. |
| Reconcile | Compare live hashes with the captured baseline | Drift is reviewed before any replacement. |
| Promote | Deliver selected sources and documented moves | Readback matches the qualified source. |

## Source delivery flow

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["Owned TMP delivery"]
        direction TB
    Live["Live source snapshot"] -->|capture HEAD and hashes| Stage["Owned TMP checkout"]
    Stage -->|run native checks| Proof["Original evidence"]
    Proof -->|compare current hashes| Drift["Reconcile live drift"]
    Drift -->|unchanged or reviewed merge| Promote["Selective delivery"]
    Promote -->|verify exact bytes| Readback["Live readback"]
    end
```

<details>
<summary><strong>Legend — staging and concurrent changes</strong></summary>

- The live checkout supplies current context. TMP receives generated output, a private build cache and original native receipts; no synthetic commit replaces a real review base.
- A source change made in parallel is reviewed before replacement. Synchronization is a per-file reconciliation, rather than a directory mirror or Git reset.
- The last step compares delivered source bytes. It does not publish artifacts, commit changes or certify external application acceptance.

</details>

<details>
<summary><strong>References — implementation and verification</strong></summary>

- [Synchronization protocol](ATF_Workspace_Synchronization.md)
- [Workspace rules](ATF_Workspace_Rules.md)
- [Native governance](../../atf-tests/README.md)

</details>

## Concurrent work and processes

- Do not reset, clean or mirror another checkout. Preserve its index and unrelated changes.
- Do not run competing Maven builds in one stage or reuse another process's target directory.
- Use a private Maven repository for concurrent binary consumers; serialize bootstrap and native JVM loading when a cache is shared.
- Do not stop a running engine, broker, emulator or foreign process to obtain resources.
- Avoid timestamp-only incremental assumptions after a source refresh; use a fresh stage when class identity is uncertain.

## Configuration and output

[config/atf.yaml](../../config/atf.yaml) is discovered from module directories. Its explicit workspace output base keeps report paths under the project artifacts directory after the YAML move.

| Data | Current location |
|---|---|
| Runtime YAML | config/atf.yaml |
| Published pairs and manifest | lib/ |
| Original source-import history | config/provenance/ |
| Agent build/cache/reports | Owned TMP stage |

## Report and document review

- Preserve original HTML, native results, renderer and exact binary identity.
- Inspect changed report surfaces in TAB MCP: ownership, disclosure, keyboard, scrolling, verdict and deep links.
- Documentation gates check structure, language, diagrams and actual local targets; a link check does not establish business acceptance.
- Keep execution time, evidence publication and final flush distinct; retain unknown versus measured zero.

[Workspace rules](ATF_Workspace_Rules.md) and [library integration](../../lib/README.md) complete this process.
