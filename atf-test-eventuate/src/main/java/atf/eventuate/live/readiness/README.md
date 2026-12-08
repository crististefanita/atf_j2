# Eventuate LIVE readiness

## At a glance

Readiness admits a prepared application invocation before any business POST. [LiveReadiness](LiveReadiness.java) owns the required checks and their ordered evidence. [LiveLabSession](../LiveLabSession.java) supplies the real probes.

| Admission order | Required observation |
|---|---|
| 1. KAFKA | Existing order/customer topics and a seekable end offset for every assigned partition |
| 2–3. ORDERS_HTTP and CUSTOMERS_HTTP | Both service health endpoints respond successfully |
| 4. CDC_HTTP | CDC readiness, including its leader check |
| 5–6. SQL_SCHEMA and SQL_READER | Compatible empty projections and verified SELECT-only witness authority |
| 7. UNKNOWN_CUSTOMER_ABSENT | The pinned unknown-customer reference does not exist |
| 8. CLEANUP_AUTHORITY | Separate account with the scoped authority required for owned cleanup |

## Interpret a snapshot

| Observation | Evidence and consequence |
|---|---|
| Every required check appears once and passes | The scenario may proceed to its planned dispatch. |
| A probe or deadline fails | The snapshot retains the successful prefix and the failed check. Later checks did not run. |
| Snapshot publication also fails | The original readiness failure stays primary, with the capture error suppressed. |
| A real invocation is refused before any business POST | The publication gate can record application NOT_RUN when the invocation identity is verified. |

[Readiness contract](../../../../../../test/java/atf/eventuate/tests/unit/live/readiness/LiveReadinessContractTest.java) qualifies the ordered gate and zero-dispatch paths with controlled inputs. [Prepared cohort](../../../../../../../../docs/reporting/ATF_Publication_Gate.md#validated-cohort) records the real closed-endpoint refusal. The [cold-start criterion](../../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) requires proof of initial business-response latency and the application consumer's assignment.
