# Reporting — J2 adoption and producer handoff

## At a glance

J2 owns Eventuate/SQL adapters, expectations and artifact acceptance. J0 owns Reporting APIs, Extent/fallback implementations and native report components. Use the [selected physical pair](../../../lib/README.Reporting.md) and [manifest](../../../lib/library-provenance.json), rather than a source checkout, to decide adoption.

<a id="report-sql-steps-116"></a>

## REPORT-SQL-STEPS-116

**Owner: J0 producer, then J2 consumer adoption.** Typed JDBC capture exists in J2. The selected Reporting pair does not yet expose the requested native SQL step API. Generic observations are the current projection, rather than a completed SQL renderer.

- Add neutral immutable SQL input and public ports for query, ordered typed binds, ordered metadata/rows, execution ID, duration, outcome and original failure classification. Do not depend on JDBC/SQL execution, H2 or application schema.
- Render one expandable SQL step in both Extent/fallback, with distinct query, parameters and result sections. Preserve duplicate labels, SQL NULL versus text null/empty, DECIMAL and failed/incomplete results.
- Configure HTML budgets separately: proposed defaults are query 4,096 characters, binds 2,048, results 16,384 and aggregate 1,048,576. These are acceptance proposals, not available configuration keys. Validate invalid/extreme values and define exact units.
- Redact before preview; retain omission counts, original sizes and completeness. Never split a Unicode code point, expose sensitive binds or infer result equality from shortened text. Assertions preview remains 240, independent of SQL budgets.
- Add native Reporting component cases for empty, wide, long, multiline and hostile content, duplicate labels, NULL/types, large rows and simultaneous execution/publication failure. Include deliberate data/geometry mutations and narrow/normal viewport inspection of every column and last row.

**Closure:** J0 delivers a qualified physical JAR/POM and native SQL API/components; J2 adopts it without SELECT replay, renderer forks or reevaluated verdicts. The same captured identity appears in both renderers with configurable truthful omission and inspected expansion/column layout.

## REPORT-FALLBACK-RESULT-WIDTH-101

**Owner: J0 geometry; J2 adoption.** Keep Warning badge fit distinct from data fidelity. Measure badge, cell and wrapper at normal and narrow widths, with an independent failing geometric mutant. A text-only assertion or another table looking correct cannot close this criterion.

## Consolidated contracts

Explicit case profiles, current timing semantics and full comparison before preview are stable [consumer contracts](../../testing/ATF_Eventuate_Testing.md). Do not reopen old adoption/timing proposals as missing APIs. Each new claim needs the selected coordinate, minimal input, expected/observed artifacts and a native producer component request.
