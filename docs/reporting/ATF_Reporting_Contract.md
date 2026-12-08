# Reporting contract for J2

## At a glance

Application-owned comparisons decide the test result. Reporting receives captured facts and evaluated checks through its public ports, then publishes the original Extent or fallback artifact.

| Boundary | Required behavior |
|---|---|
| Application | Explicit expected values and provenance |
| Test Kit | One full-value comparison and phase reconciliation |
| Publisher | Scenario identity, phase, cause and captured timing |
| Renderer | Faithful presentation, redaction, disclosures and navigation |
| Inspection | Original HTML and independently checked native outcome |

## Interpret the verdicts

| Observation | Outcome authority |
|---|---|
| A test deliberately handles and verifies an error | Native assertions may confirm PASS. |
| An execution error escapes the test | Native FAIL retains the cause and any earlier passing comparisons. |
| A controlled negative probe verifies a refusal | The probe may pass while its captured invocation remains FAIL. |
| Rendering or publication fails | Preserve the original HTTP/JDBC outcome and record the artifact failure. |

## J2 projections

The [Eventuate projection guide](../../atf-test-eventuate/src/main/java/atf/eventuate/reporting/README.md#find-the-evidence-in-a-report) maps captured HTTP, convergence, Kafka and SQL to report sections. For a SQL-only case, use the [SQL module's acceptance profile](../../atf-sql/README.md#native-verification).

## Inspection

Check scenario and phase ownership, all assertion rows, independent disclosure, keyboard, scrolling and Fails navigation. Inspect both renderers after a relevant adapter or layout change.

[Display](ATF_Reporting_Display_Contract.md) and [capture](ATF_Evidence_Capture_Contract.md) define the remaining boundaries.
