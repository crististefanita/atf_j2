# Evidence capture

## At a glance

Capture once at the execution boundary, before rendering. Keep the native outcome, original cause and observed provenance independently inspectable.

| Evidence | Required identity |
|---|---|
| HTTP | Request, response availability, attempt history and source |
| Convergence | Expected order, bounded budget, ordered reads and terminal reason |
| JDBC | Execution ID, typed binds, ordered columns/rows, completeness and cleanup state |
| Kafka | Observer baseline, topic/partition/offset and correlated message/aggregate IDs |

## Publication

- Scope observations to their actual invocation and phase.
- Do not reread SQL or replay a request to fill a missing report body.
- Preserve a final snapshot when execution fails; attach secondary collection/publication errors without replacing the original.
- Keep MOCK ordinals distinct from broker offsets and fixture effects distinct from application persistence.

[Eventuate report projection](../../atf-test-eventuate/src/main/java/atf/eventuate/reporting/README.md) owns the phase mapping. [Order convergence](../../atf-test-eventuate/src/main/java/atf/eventuate/await/README.md) owns the terminal snapshot, and [SQL](../../atf-sql/README.md) owns generic JDBC capture.
