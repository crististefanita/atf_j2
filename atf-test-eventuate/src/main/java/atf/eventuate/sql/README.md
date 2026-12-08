# Eventuate JDBC witness

## At a glance

This package reads reservation effects from the embedded fixture schema. The JDBC witness opens a reader connection and the case supplies independent expected effects.

## Two JDBC routes

| Route | Read and projection | Expected effects |
|---|---|---|
| Embedded H2 | [JdbcOrderEffectsReader](JdbcOrderEffectsReader.java) executes one parameterized SELECT by order ID and publishes SqlEffectsSnapshot. | [ReservationEffectContract](ReservationEffectContract.java) checks completeness, order ID, cardinality, exact credit and state. |
| Application MySQL | [LiveSqlWitness](../live/sql/LiveSqlWitness.java) uses [atf-sql](../../../../../../../atf-sql/README.md) for two SELECTs under one remaining deadline, then projects order and reservation rows. | [LiveOrderChecks](../../../../../test/java/atf/eventuate/tests/e2e/support/LiveOrderChecks.java) compares application-specific identities, amounts and effects. |

## What survives a failure

- Embedded failure keeps the rows accumulated before the failure. If publishing that snapshot also fails, the original read error stays primary.
- LIVE projection retains query text and numeric binds, mapped rows and failure text. Ordered raw execution snapshots are still an [open SQL criterion](../../../../../../../docs/feedback/runtime/ATF_SQL_Feedback.md#sql-application-witness-118).

## Verification

| Question | Native owner |
|---|---|
| Are fixture effects visible through a separate connection after commit, and what remains after rollback or refusal? | [Transaction component](../../../../../test/java/atf/eventuate/tests/component/sql/EventuateSqlTransactionComponentTest.java) |
| Do identity and distinct-effect expectations hold across repeated fixture delivery? | [Identity component](../../../../../test/java/atf/eventuate/tests/component/sql/EventuateSqlIdentityComponentTest.java) |
| Does failure retain its original cause and report evidence? | [Failure component](../../../../../test/java/atf/eventuate/tests/component/sql/EventuateSqlFailureComponentTest.java) |
| Was the actual application schema and witness exercised? | [Prepared LIVE cohort](../../../../../../../docs/reporting/ATF_Publication_Gate.md#validated-cohort) |

The H2 UNIQUE constraint belongs to the fixture. [Upstream idempotency](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-idempotency-02) requires real delivery and independent effects.
