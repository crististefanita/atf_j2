# Owned Eventuate data cleanup

## At a glance

Cleanup is a bounded operation over exact invocation-owned identities. It cannot replay POST, delete a customer-wide population or change the original test verdict.

| Entry | Responsibility |
|---|---|
| [OwnedData](OwnedData.java) | Unique marker, dispatch/acknowledgement state and immutable ownership snapshot |
| [CleanupSnapshot](CleanupSnapshot.java) | CLEAN, NOT_REQUIRED, UNCERTAIN or FAILED, committed counts and retained ownership |
| [JdbcOwnedCleanup](JdbcOwnedCleanup.java) | Exact bound deletes, rollback and a separate committed readback |
| [OriginalCleanupEvidence](OriginalCleanupEvidence.java) | Admit a failed real individual run using original XML, source/profile and unchanged HTML |
| [OwnedDataReconciliation](OwnedDataReconciliation.java) | Explicit later read-only correlation, followed by scoped cleanup only when safe |
| [ReconcileOwnedDataCommand](ReconcileOwnedDataCommand.java) | Separate private cleanup receipt; original FAIL remains unchanged |

## Safe disposition

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8}}}%%
flowchart LR
    subgraph Boundary["Owned cleanup"]
        direction TB
        Ledger["Captured owned identity"] -->|terminal effects acknowledged| Delete["Scoped transactional deletion"]
        Ledger -->|outcome still in flight| Uncertain["UNCERTAIN, preserve data"]
        Delete -->|commit then another connection| Readback["Independent absence proof"]
        Uncertain -->|explicit later observation, no POST| Reconcile["Original-failure reconciliation"]
        Reconcile -->|exact terminal ownership established| Delete
    end
```

<details>
<summary><strong>Legend — cleanup and uncertainty</strong></summary>

- An acknowledgement and captured terminal effects allow exact cleanup. A timed-out POST can still commit later; absence at that instant is not successful cleanup.
- The marker and IDs survive in the private receipt, including failure. Foreign markers, ambiguous populations and unrelated referenced data prevent deletion.
- Explicit later reconciliation consumes a separate existing read bound. Its result supplements the original native FAIL and cannot become application PASS.

</details>

<details>
<summary><strong>References — operations and verification</strong></summary>

- [Cleanup contracts](../../../../../../test/java/atf/eventuate/tests/unit/live/cleanup/OwnedCleanupContractTest.java)
- [Explicit setup/reconciliation](../../../../../../../../atf-setup/README_Eventuate.md)
- [Publication boundary](../../../../../../../../docs/reporting/ATF_Publication_Gate.md)

</details>

## Read the cleanup status

| Status | How to interpret it |
|---|---|
| NOT_REQUIRED | No business mutation was attempted. |
| CLEAN | Committed readback found zero remaining orders, customers and reservations in scope. |
| UNCERTAIN | Dispatch, identity or terminal state remains ambiguous. Retain the data and original run for explicit reconciliation. |
| FAILED | The cleanup or committed readback failed. Keep its failure alongside the original execution outcome. |
