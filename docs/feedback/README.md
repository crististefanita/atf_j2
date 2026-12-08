# J2 improvement criteria

## At a glance

This registry tracks open, owned gaps. Stable behavior belongs in project/module contracts; historical execution receipts remain separate. Priority scores measure action order, rather than a demonstrated module quality score.

| Responsibility | Owner criteria |
|---|---|
| Application and infrastructure | [Runtime](runtime/README.md) |
| Published libraries and adoption | [Libraries](libraries/README.md) |
| Documentation and provenance | [Quality](quality/README.md) |

## Current action order

| Priority / 100 | Criterion | Impact and missing proof |
|---|---|---|
| 90 | [EVT-LOCAL-01](runtime/ATF_Eventuate_Feedback.md#evt-local-01) | First-request timeouts and the complete real application cohort |
| 88 | [EVT-IDEMPOTENCY-02](runtime/ATF_Eventuate_Feedback.md#evt-idempotency-02) | Two deliveries with one independent real effect; depends on application readiness |
| 85 | [SQL-APPLICATION-WITNESS-118](runtime/ATF_SQL_Feedback.md#sql-application-witness-118) | Correct schema and raw-to-domain evidence retention |
| 84 | [EVT-KAFKA-CAPTURE-121](runtime/ATF_Eventuate_Feedback.md#evt-kafka-capture-121) | Bound keys, envelope fields and aggregate retained evidence |
| 84 | [SETUP-PRIMARY-FAILURE-87](runtime/ATF_Setup_Feedback.md#setup-primary-failure-87) | Preserve the first failure if receipt/close also fails |
| 82 | [SQL-DIAGNOSTIC-CAPTURE-120](runtime/ATF_SQL_Feedback.md#sql-diagnostic-capture-120) | Bound captured diagnostics without replacing the Throwable |

## Closure discipline

A criterion names an observable counterexample, ownership, required behavior and independent closure evidence. Keep the first failed run visible; a later PASS does not erase it. Do not equate MOCK/H2/synthetic infrastructure with application saga acceptance.

J0 owns producer implementation/native regressions. J2 owns application oracles, adapters and binary adoption. No module-count penalty or request to add browser modules applies to J2.

- [Test-change controls](../governance/ATF_Test_Changes_Baseline.md) authorize exact protected paths against a real Git base.
- They are separate from implementation TODOs and from proof that a command passed.
