# Eventuate — application tests and evidence

## At a glance

Eventuate owns order scenarios and independent witnesses, with MOCK as the default. Main contains reusable adapters. Test contains JUnit wiring, deterministic fixtures and case expectations.

| Boundary | Owner |
|---|---|
| [API client](src/main/java/atf/eventuate/api/EventuateApiClient.java) | Finite MOCK transport and an explicit executor composition seam |
| [Order convergence](src/main/java/atf/eventuate/await/README.md) | Remaining budget, ordered reads and terminal history |
| [Message evidence](src/main/java/atf/eventuate/messaging/README.md) | Fixture identities, distinct deliveries and independent effects |
| [Embedded SQL witness](src/main/java/atf/eventuate/sql/README.md) | JDBC reads independent of the fixture writer |
| [LIVE composition](src/main/java/atf/eventuate/live/README.md) | HTTP, Kafka positions and application SQL mapping |
| [Report projection](src/main/java/atf/eventuate/reporting/README.md) | Serial report owner, phase evidence and close before qualification |
| [Captured-evidence review](src/main/java/atf/eventuate/review/README.md) | Read-only admission of original MOCK HTML and XML |
| [Publication qualification](src/main/java/atf/eventuate/publication/README.md) | Same-run native evidence, independent report profiles and public copy readback |

## Run and invocation lifecycle

Follow the [report projection lifecycle](src/main/java/atf/eventuate/reporting/README.md#run-and-invocation-lifecycle) from invocation evidence to original HTML and same-run receipt.

## Choose the evidence route

The [native selection map](../docs/testing/ATF_Eventuate_Testing.md) distinguishes offline MOCK and H2, the synthetic infrastructure probe and real application acceptance.

## Native selections

~~~powershell
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateComponentSuite,EventuateSqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

Run from an owned TMP checkout. Use the [report owner's verification map](src/main/java/atf/eventuate/reporting/README.md) for the corresponding Extent/fallback checks.

## LIVE admission and cleanup

The [LIVE atlas](src/main/java/atf/eventuate/live/README.md) traces admission, single-dispatch POSTs, bounded GETs, terminal witnesses and owned-data cleanup. [Setup](../atf-setup/README_Eventuate.md) provisions explicitly and does not run through Maven.

Use [native selections](../docs/testing/ATF_Eventuate_Testing.md) and the [qualified cohort](../docs/reporting/ATF_Publication_Gate.md#validated-cohort) to distinguish prepared-lab results from the [open cold-start criterion](../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01).

## Local evidence review

The [LangGraph pilot](../atf-tests/src/test/review/README.md) checks captured MOCK evidence. The [publication package](src/main/java/atf/eventuate/publication/README.md) qualifies the original artifacts of an explicit LIVE run.
