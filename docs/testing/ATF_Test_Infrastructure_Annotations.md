# Test infrastructure annotations

## At a glance

Test Kit classifies native tests and supplies audited assertion infrastructure. Consumer annotations compose that public contract with a local lifecycle adapter.

| Category | Reporting expectation |
|---|---|
| Unit | A focused native contract; no automatic Extent requirement |
| Component | Explicit expected/actual comparisons in the standard collapsible audit |
| Integration suite | Finite selection and one correctly owned report scope where configured |
| LIVE E2E | Explicit opt-in and actual application evidence |

## Consumer adapters

- Eventuate annotations bind the application extension and invocation-scoped collector.
- SQL annotations bind native JDBC component evidence and recorded comparisons.
- A composed annotation must resolve to exactly one test layer; imports and meta-annotation graphs remain visible to governance.
- A suite does not inherit acceptance from another consumer or from an unexecuted class in a dependency.

[Test Kit guide](../../lib/README.TestKit.md), [native selections](ATF_Testing_Guide.md) and [governance](../../atf-tests/README.md) own the detailed boundaries.
