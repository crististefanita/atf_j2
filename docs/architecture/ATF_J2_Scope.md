# J2 scope and ownership

## At a glance

J2 owns SQL, Validation, Setup, Eventuate and Tests as five local modules. Its source inventory is explicit; missing modules cannot silently reduce a required check.

| Surface | Owned here | Boundary |
|---|---|---|
| Business | Eventuate expectations, correlation and adapters | Saga, deduplication and CQRS remain application behavior. |
| JDBC | Generic reads and immutable captured values | Driver configuration and application schema belong to the consumer. |
| Laboratory | Explicit owned scripts and profiles | Existing engine and foreign resources are preserved. |
| Governance | Local wrappers, fixtures and required rule selection | Shared algorithms come from the physical Governance Kit JAR. |

## External platform

[lib](../../lib/README.md) owns the current physical pairs and [provenance](../../lib/library-provenance.json). Core, Reporting, Console, Mock, Test Kit and Governance Kit source/native tests remain at their producer.

## Evidence limits

- MOCK qualifies transport and contract behavior, rather than broker processing.
- H2 qualifies the embedded witness and transactions, rather than the application schema or deduplication.
- Synthetic Kafka/MySQL probes qualify their selected infrastructure path; application acceptance requires the actual service/CDC scenario.
- A declared or compiled LIVE suite does not establish a successful E2E run.

[Open application criteria](../feedback/runtime/ATF_Eventuate_Feedback.md) name the missing proof. [Build safety](../execution/ATF_Build_And_Execution_Safety.md) governs execution.
