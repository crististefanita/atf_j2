# Eventuate native selections

## At a glance

Eventuate keeps deterministic MOCK, embedded SQL and prepared LIVE suites separate. Each invocation owns expected values, phase-scoped facts and auditable comparisons.

| Entry | Selected responsibility | Evidence identity |
|---|---|---|
| [EventuateComponentSuite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateComponentSuite.java) | API, convergence and message-evidence fixtures | Finite MOCK routes and MOCK_EVENT_FEED fixture ordinals |
| [EventuateSqlComponentSuite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateSqlComponentSuite.java) | Transaction visibility, identity and JDBC failures | Embedded H2 fixture schema |
| [Infrastructure probe](../../atf-setup/README_Eventuate.md) | Real Kafka/MySQL connectivity and correlation | Synthetic business event |
| [EventuateLiveE2eSuite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateLiveE2eSuite.java) | Approval, insufficient credit and unknown customer | Application HTTP, terminal Kafka and independent SQL |

## Terminal evidence

| Concern | Contract owner |
|---|---|
| Terminal HTTP or report evidence missing | [Report projection](../../atf-test-eventuate/src/main/java/atf/eventuate/reporting/README.md) |
| A read did not converge or lost its timing | [Order convergence](../../atf-test-eventuate/src/main/java/atf/eventuate/await/README.md) |
| An independent SQL read or cleanup failed | [Eventuate JDBC witnesses](../../atf-test-eventuate/src/main/java/atf/eventuate/sql/README.md) and [owned cleanup](../../atf-test-eventuate/src/main/java/atf/eventuate/live/cleanup/README.md) |

## Artifact matrices

Select individual classes or an explicit suite. The [report owner's verification map](../../atf-test-eventuate/src/main/java/atf/eventuate/reporting/README.md) identifies independent artifact profiles and the controls for each evidence path.

## Application acceptance

The prepared LIVE cases require actual service/CDC readiness, application schema mapping and independent Kafka/SQL correlation. A synthetic broker event or H2 fixture cannot close [EVT-LOCAL-01](../feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01).

Use the [evidence catalog](ATF_Evidence_Catalog.md) to compare original nominal runs, controlled readiness refusals and cleanup after a native failure.
