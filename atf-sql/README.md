# SQL — bounded JDBC observations

## At a glance

SQL is one of J2's five local modules. Main code uses only JDK 21. The consumer owns the driver, connection factory, schema, expected values and verdict; Reporting and H2 are test dependencies.

| Entry | Responsibility |
|---|---|
| [SqlQuery](src/main/java/atf/sql/query/SqlQuery.java) | SQL template and ordered typed binds, with no interpolation |
| [SqlExecutor](src/main/java/atf/sql/execution/SqlExecutor.java) | New connection, one monotonic budget and one execution |
| [SqlSnapshot](src/main/java/atf/sql/result/SqlSnapshot.java) | Immutable identity, metadata, rows, timing and outcome |
| [SqlExecutionFailure](src/main/java/atf/sql/execution/SqlExecutionFailure.java) | Original Throwable and distinct execution/publication origins |
| [SqlValues](src/main/java/atf/sql/value/SqlValues.java) | Defensive values and shared capture accounting |

## Execute once, publish captured facts

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["JDBC snapshot outcome"]
        direction TB
    Query["SQL template and binds"] -->|check input budget| JDBC["One JDBC execution"]
    JDBC -->|all captured and closed| Complete["COMPLETE snapshot"]
    JDBC -->|row or cell prefix retained| Incomplete["INCOMPLETE snapshot"]
    JDBC -->|execution fails| Failed["FAILED snapshot"]
    Complete -->|publish once| Sink["Consumer evidence sink"]
    Incomplete -->|publish explicit limit| Sink
    Failed -->|retain original cause| Sink
    end
```

<details>
<summary><strong>Legend — capture outcome and test verdict</strong></summary>

- A capture outcome is a JDBC observation, rather than a test verdict. An expected failure can satisfy the case while the SQL snapshot remains FAILED.
- COMPLETE requires complete rows and cells and confirmed closure. INCOMPLETE discloses a retained row or cell prefix.
- FAILED retains complete preceding rows and the original cause.
- If only the sink fails after a complete SELECT, the snapshot stays COMPLETE and the failure origin is PUBLICATION. Neither the sink nor Reporting reruns SQL.

</details>

<details>
<summary><strong>References — implementation and verification</strong></summary>

- [Executor](src/main/java/atf/sql/execution/SqlExecutor.java)
- [Snapshot contract](src/main/java/atf/sql/result/SqlSnapshot.java)
- [Failure attachment](src/main/java/atf/sql/execution/SqlExecutionFailure.java)
- [Native cases](src/test/java/atf/sql/tests/component)

</details>

## Interpret the snapshot

| Observed boundary | Consumer action |
|---|---|
| COMPLETE | Use the ordered rows and metadata. Closure was confirmed. |
| INCOMPLETE | Inspect the retained prefix and explicit capture limit. requireComplete rejects it. |
| FAILED | Inspect the complete preceding rows and original cause. Column or aggregate budget exhaustion after execution begins can produce FAILED. |
| Closure unconfirmed | Retain uncertainty about resource state. Client expiry alone cannot qualify server cancellation. |
| Sink fails after successful SELECT | Keep the same COMPLETE snapshot and classify the failure as PUBLICATION. |

- Metadata and rows preserve order, including duplicate labels. SQL NULL, text null, empty text and DECIMAL remain distinct.
- Capture copies binary values and uses java.time for temporal values. Unsupported types fail explicitly.

## Limits and connection policy

| Default capture limit | Value |
|---|---:|
| Rows | 1,000 |
| Columns | 128 |
| Text per cell | 16,384 UTF-16 characters |
| Binary per cell | 16,384 bytes |
| Aggregate payload | 4,194,304 conservative units, including SQL, binds, metadata and NULL cells |

- SqlCaptureLimits bounds retained ATF query/result evidence. The executor refuses a template and binds exceeding the aggregate limit before dispatch.
- Fetch size is a driver hint. Throwable descriptions need their own [bounded projection](../docs/feedback/runtime/ATF_SQL_Feedback.md#sql-diagnostic-capture-120).

| Control | Contract |
|---|---|
| Time budget | The factory receives remaining time for driver deadlines. The outer budget covers connection and reading, including JDBC's second-granularity query timeout. |
| Expiry and release | Expiry attempts cancellation/abort and invalidates the executor. Close waits at most one second for the worker and records unconfirmed release if needed. |
| Privileges | Use a SELECT-only principal. Read-only mode is a driver policy. |
| Driver acknowledgement | LIVE uses REQUIRED. H2 fixtures use REQUESTED because H2 ignores the flag. |
| Publication | Sensitive binds are marked for display. Keep raw snapshot values private. |

<a id="native-verification"></a>

## Native verification

Run in an owned TMP checkout:

~~~powershell
mvn -B -ntp -pl atf-sql -am "-Dtest=SqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

| Proof | Native owner |
|---|---|
| Typed rows, duplicate labels, exact DECIMAL and payload limits | [Result component](src/test/java/atf/sql/tests/component/SqlResultComponentTest.java) |
| Independent visibility of committed effects | [Transaction component](src/test/java/atf/sql/tests/component/SqlTransactionComponentTest.java) |
| Timeout, original cause and resource closure | [Failure component](src/test/java/atf/sql/tests/component/SqlCaptureFailureComponentTest.java) |
| Extent/fallback projection and independent method profiles | [Report acceptance](src/test/java/atf/sql/tests/support/acceptance/SqlReportAcceptance.java) |

The test extension projects captured facts through the public Reporting APIs. SQL-specific query/result steps remain a [J0 adoption request](../docs/feedback/libraries/ATF_Reporting_Consumer_Feedback.md). Assertions use the 240-character preview.
