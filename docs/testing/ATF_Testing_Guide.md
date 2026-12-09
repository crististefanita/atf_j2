# J2 testing guide

## At a glance

Use the [testing strategy](../ATF_TestingStrategy.md) to choose the level and the [matrix](#j2-test-matrix) to find the native selection, command and evidence.

<a id="j2-test-matrix"></a>

## Test matrix

| Level | Native selection | Command and prerequisites | Evidence and scope |
| --- | --- | --- | --- |
| Unit | [SQL contract](../../atf-sql/src/test/java/atf/sql/tests/unit/SqlQueryContractTest.java), [SQL failure](../../atf-sql/src/test/java/atf/sql/tests/unit/SqlExecutorFailureTest.java), [Eventuate order](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/EventuateOrderContractTest.java), [convergence](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/EventuateConvergenceEvidenceTest.java) and [terminal evidence](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/EventuateTerminalEvidenceTest.java) | [Local unit commands](#j2-unit-selections) | Surefire XML and original diagnostics for isolated rules. |
| SQL component | [SqlComponentSuite](../../atf-sql/src/test/java/atf/sql/tests/suites/SqlComponentSuite.java) | [Local component commands](#j2-component-selections), using embedded H2 and controlled JDBC inputs | Surefire XML and the suite report cover typed results, transaction visibility and failures. [SQL report contract](../../atf-sql/README.md#native-verification) |
| Eventuate MOCK component | [EventuateComponentSuite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateComponentSuite.java) | [Local component commands](#j2-component-selections), using finite API and message fixtures | Surefire XML and the suite report cover fixture routes, convergence and message ordinals. [Historical component reports](reports/README.md) |
| Eventuate H2 component | [EventuateSqlComponentSuite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateSqlComponentSuite.java) | [Local component commands](#j2-component-selections), using the embedded fixture schema | Surefire XML and the suite report cover independent JDBC reads, transaction visibility, identity and failures in H2. [Historical component reports](reports/README.md) |
| Governance | [WholeAtfGovernanceSuiteTest](../../atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java), [library contract](../../atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java) and [library integrity](../../atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java) checks | [Local governance command](#j2-governance-selection), using Node.js and the reactor's pinned libraries | Surefire XML and original diagnostics for repository policy, library contracts and provenance. |
| Infrastructure integration | [Run-EventuateAcceptance](../../atf-setup/Run-EventuateAcceptance.ps1) | [Infrastructure probe recipe](../../atf-setup/README_Eventuate.md), using real Kafka and MySQL with explicitly owned resources | Original probe report and receipt cover a synthetic event. [Historical infrastructure evidence](reports/README.md) |
| Prepared LIVE E2E | [EventuateLiveE2eSuite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateLiveE2eSuite.java) | [LIVE admission and command](#j2-live-selection), after the readiness, schema and memory gates | Original Surefire XML, report and run facts tie application HTTP to terminal Kafka and independent SQL. [Evidence catalog](ATF_Evidence_Catalog.md) · [Qualified prepared cohort](../reporting/ATF_Publication_Gate.md#validated-cohort) |

## Commands

Run from the root of an owned TMP checkout with JDK 21 and Maven. Use a private Maven repository when another consumer is active. The unit, component and governance commands select local checks.

<a id="j2-unit-selections"></a>

### Unit checks

~~~powershell
mvn -B -ntp -pl atf-sql -am "-Dtest=SqlQueryContractTest,SqlExecutorFailureTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateOrderContractTest,EventuateConvergenceEvidenceTest,EventuateTerminalEvidenceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

<a id="j2-component-selections"></a>

### Component suites

~~~powershell
mvn -B -ntp -pl atf-sql -am "-Dtest=SqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateSqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

<a id="j2-governance-selection"></a>

### Reactor governance

~~~powershell
mvn -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

## Reporting acceptance

Read the selected module's `target/surefire-reports` first. Match the case and verdict to the corresponding HTML when the selection emits one. Expand the component assertions and inspect the evaluated comparisons and original captured cause when the fixture exercises a failure.

Run the existing [SQL](../../atf-sql/README.md#native-verification) or [Eventuate](ATF_Eventuate_Testing.md) artifact acceptance selection when the report contract is in scope. Retain the original receipt for each execution.

<a id="j2-live-selection"></a>

## LIVE admission

Follow the [laboratory recipe](../../atf-setup/README_Eventuate.md) to prepare a sealed runtime, qualify observer, service and CDC readiness, and check the schema, cleanup grants and memory budget before dispatch. Set `$runtimeDirectory` to that sealed runtime and `$runDirectory` to a fresh output directory.

~~~powershell
./atf-setup/Run-RemoteEventuateSelection.ps1 -RuntimeDirectory $runtimeDirectory -Selection live-suite -Renderer EXTENT -OutputDirectory $runDirectory
~~~

Use the [publication gate](../reporting/ATF_Publication_Gate.md) to review the original run under the same selection and renderer. Complete application acceptance still includes the cold-start criterion. [Application acceptance criteria](../feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01)
