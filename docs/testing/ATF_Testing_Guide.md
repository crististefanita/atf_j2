# J2 testing guide

## At a glance

The [canonical strategy](../ATF_TestingStrategy.md) owns layer/evidence policy; this guide owns executable selections.

Select native tests explicitly and retain what the selection actually executed. Unit, component, governance and prepared LIVE E2E have different evidence boundaries.

| Level | Native witness | Limit |
|---|---|---|
| Unit | SQL value/failure contracts and Eventuate policy tests | No mandatory report publication |
| Component | [SQL suite](../../atf-sql/src/test/java/atf/sql/tests/suites/SqlComponentSuite.java), [MOCK suite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateComponentSuite.java) | Fixtures qualify the selected ATF contract. |
| Embedded application witness | [Eventuate SQL suite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateSqlComponentSuite.java) | H2 is distinct from the deployed application schema. |
| Governance | [Whole suite](../../atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java) | Local policy and loaded shared-library mechanisms |
| LIVE E2E | [Opt-in suite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateLiveE2eSuite.java) | Requires the actual laboratory and remains separately qualified. |

## Commands

Run from the root of an owned TMP stage, with a private Maven repository when another consumer is active.

```powershell
mvn -B -ntp -pl atf-sql -am "-Dtest=SqlQueryContractTest,SqlExecutorFailureTest,SqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateComponentSuite,EventuateSqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

## Reporting acceptance

Keep native results and report inspection separate. Report-producing components use standard collapsible assertions; controlled errors must preserve both the intended test result and the original captured cause.

The SQL and Eventuate acceptance mains retain original per-selection receipts. Their execution is an additional matrix, not automatic evidence from compiling the support class.

## LIVE admission

Read [Setup](../../atf-setup/README_Eventuate.md), confirm observer/service/CDC readiness and admit the available memory budget before the first mutation. Do not increase a timeout or replay a POST to repair a failed precondition.
