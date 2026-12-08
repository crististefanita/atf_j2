# ATF code and testing practices

## At a glance

Keep observations, expectations and rendering as separate responsibilities. Reuse an existing platform mechanism before adding a consumer-specific implementation.

## Ownership

- Main code owns reusable behavior, typed values and application adapters; test scope owns JUnit, fixture writers and native acceptance.
- SQL owns generic JDBC capture; Eventuate owns schema mapping and business expectations.
- Library algorithms and native producer regressions remain at J0; J2 retains its explicit policy and consumer tests.
- Keep packages cohesive within the enforced budget of eight classes; split by responsibility rather than increasing the limit.

## Execution and failures

- Use a single remaining deadline across bounded reads. Do not renew it at each retry.
- Do not replay mutations to produce a report or recover evidence.
- Preserve the original exception; cleanup and publication failures are secondary when execution already failed.
- Keep complete, incomplete, failed and unavailable evidence distinct. Measured zero is different from unknown time.
- Immutable observations must not retain Connection, Statement, ResultSet or caller-owned mutable data.

## Assertions

- Compare full values once before redaction or preview formatting.
- Component and E2E checks publish standard collapsible expected/actual comparisons.
- Unit tests qualify a small contract and do not automatically publish Extent.
- An expected transport/SQL error can belong to a passing test; an unconsumed error remains failure.

## Verification and maintenance

Use the smallest native selection that demonstrates the change, then the required affected suite. Keep negative and repaired cases; never manufacture green by dropping a check or refreshing a historical hash.

Configuration and path changes require real readers and fixtures to move together. Follow the [build process](../../execution/ATF_Build_And_Execution_Safety.md) and [governance boundary](../ATF_Governance_Library.md).
