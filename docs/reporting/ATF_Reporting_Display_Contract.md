# Reporting display and budgets

## At a glance

Preview limits affect presentation after full-value evaluation. The [YAML](../../config/atf.yaml) owns current configured limits; [published Reporting](../../lib/README.Reporting.md) owns rendering and redaction.

| Budget | Current J2 policy | Boundary |
|---|---|---|
| Assertion preview | 240 characters | Full comparison precedes the preview. |
| Generic body display | 12,000 characters | Bounded JSON observations; not an unlimited hidden payload. |
| JDBC capture | SQL capture policy | Different from an HTML limit. |
| Future SQL-specific display | Explicit library capability and adoption | Do not invent unavailable YAML properties. |

## Tables and disclosure

- Retain semantic columns and available content width, with space allocated to actual content.
- Preserve a visible result cell, long-value wrapping and access to the last row/column.
- Nested disclosures retain independent state and support keyboard activation.
- A partial capture and a display-truncated full result are different facts.

## Time

Explicit execution timing is separate from evidence publication and final flush. Preserve unknown versus measured zero; do not infer a complete phase execution from publication timestamps.

[Inspection](ATF_Large_Report_Navigation.md) names the required original-artifact checks.
