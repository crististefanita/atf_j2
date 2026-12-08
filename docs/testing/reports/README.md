# Published J2 test reports

## At a glance

These reports record specific component and infrastructure runs. The [testing strategy](../../ATF_TestingStrategy.md) explains the evidence boundaries. Consult the [evidence catalog](../ATF_Evidence_Catalog.md) for current acceptance and publication criteria.

| Level | Recorded run | Result | Files |
|---|---|---|---|
| Component | Eventuate MOCK, 7 December 2026 | 3 passing tests | [Extent](eventuate-component-extent.html) · [Native results](eventuate-components.json) |
| Component | Eventuate SQL on H2, 7 December 2026 | 3 passing tests | [Extent](eventuate-sql-extent.html) · [Native results](eventuate-components.json) |
| Setup E2E | Remote Podman provisioning, 7 December 2026 | 2 passing rounds | [Probe receipt](podman-setup-e2e.json) |
| Integration | Real Kafka and MySQL, 1 November 2026 | 14 passing comparisons | [Original HTML report](infrastructure-2026-11-01.html) · [Original receipt](infrastructure-2026-11-01.json) |

## Read the evidence

- The infrastructure probe used a synthetic event. Its receipt records one Kafka capture, two SQL executions and application status `NOT_RUN`.
- The remote Podman probe checked temporary container start and cleanup, plus connection reuse.
- Download the original HTML and open it locally to inspect phases and assertions. Use the JSON receipts to check run identities and result scope.

## Current application acceptance

The [Eventuate laboratory guide](../../../atf-setup/README_Eventuate.md) defines readiness and native selections. The [publication gate](../../reporting/ATF_Publication_Gate.md#validated-cohort) records the separately qualified prepared application cohort.
