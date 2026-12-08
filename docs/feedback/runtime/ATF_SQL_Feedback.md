# SQL — remaining improvement criteria

## At a glance

Typed queries/binds, immutable bounded snapshots and original execution causes are implemented in [SQL](../../../atf-sql/README.md). H2, synthetic MySQL and application-schema qualification retain distinct provenance. Native SQL HTML belongs to the [J0 handoff](../libraries/ATF_Reporting_Consumer_Feedback.md).

<a id="sql-application-witness-118"></a>

## SQL-APPLICATION-WITNESS-118

**Priority: 85/100. Owner: J2 Eventuate schema mapping.**

The [LIVE mapper](../../../atf-test-eventuate/src/main/java/atf/eventuate/live/sql/LiveSqlWitness.java) collects generic snapshots internally. LiveSqlSnapshot keeps query templates, numeric binds and domain rows. It drops the generic execution IDs, column metadata and per-query outcome/closure fields.

The prepared cohort verified the pinned schema, grants and both SELECTs in all three scenarios, individually and by suite. The [embedded reader](../../../atf-test-eventuate/src/main/java/atf/eventuate/sql/README.md) still uses direct JDBC and its fixture schema.

- Preserve raw snapshots, typed binds, execution IDs, prior rows, outcomes and cleanup through domain projection, including a failed second SELECT or mapper.
- Reuse generic execution in the embedded reader only while preserving its existing contract; business schema stays outside generic SQL.
- Both LIVE SELECTs already take time from one deadline. Exercise that deadline across two connections and prove failed mapping and refused publication without repeating SELECT.

**Remaining closure:** retain ordered raw captures alongside the domain projection and prove a failed second SELECT or mapper with read-only evidence. The nominal domain witness is already qualified.

## SQL-DRIVER-CONTRACT-119

**Priority: 77/100. Owner: SQL and the adopting driver consumer.** H2/MySQL evidence is not qualification of arbitrary JDBC drivers. Cancel, LOB streaming, fetch size and read-only have driver-specific semantics.

Extend the matrix only for an actually adopted driver: slow connection, blocked ResultSet, unsupported abort, failed close and buffering. Separate client expiry, confirmed resource closure and server cancellation. A failed partial row retains complete preceding rows; capturing a partial row requires an explicit new model.

- **Closure:**
- each declared driver has finite negatives and real provenance.
- Do not confuse driver allocation with retained payload limits.

<a id="sql-diagnostic-capture-120"></a>

## SQL-DIAGNOSTIC-CAPTURE-120

**Priority: 82/100. Owner: SQL diagnostic projection.** SqlSnapshot.Failure messages/suppressed descriptions remain outside the query/bind/metadata/cell budget. A controlled 256-unit capture still retained a 1,048,576-character primary message and 64 secondary descriptions totaling 525,760 characters; Throwable identity and one connection attempt were preserved.

Add an explicit bounded prefix, secondary-count limit and omission metadata. Keep the original Throwable unchanged and accessible to its owner. Prove huge messages, many suppressed causes and simultaneous cleanup/sink failure, with the omission visible in snapshots and both consumer artifacts.

- **Closure:**
- captured diagnostics obey their policy while exception identity remains intact.
- JDBC capture, HTML query/results budgets and assertions preview 240 are independent.
- This does not claim bounded driver allocation.

## SQL-HARNESS-DIAGNOSTICS-122

**Priority: 79/100. Owner: SQL test acceptance support.** The first matrix stopped with an opaque MutableTestExecutionSummary failure identity, while HTML retained SQLTimeoutException. An isolated later matrix passed 12 reports/36 invocations with four intended failures; that PASS does not erase the first failure or establish timing stability.

Persist the selected case, original cause/suppressed, expected/observed JUnit and container counts, exact artifact path and a partial receipt before early exit. Prove setup/container failure, wrong exception type, timeout and failed publication. Reuse neutral mechanics only after these concrete contracts; SQL expectations and artifact oracles stay native.

**Closure:** a failed matrix exposes the actionable original cause and partial evidence without increasing a budget or hiding the failed invocation.
