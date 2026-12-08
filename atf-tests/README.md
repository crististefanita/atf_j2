# Tests — native J2 governance

## At a glance

J2 owns its required five-module inventory, local policies, JUnit wrappers and negative fixtures. Shared Markdown algorithms execute from the physical Governance Kit JAR. Producer source and native regressions remain in J0.

| Gate | Native responsibility |
|---|---|
| [WholeAtfGovernanceSuiteTest](src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java) | Reactor, ownership, test changes, readability, documentation and selections |
| [J2GovernanceSuite](src/test/java/atf/j2/governance/J2GovernanceSuite.java) | J2 deployment, ownership, consumer selection, layout and adoption |
| PlatformLibraryContractTest / PlatformLibraryIntegrityTest | Physical pairs, byte identity, flat layout and rejected mutations |
| [GovernanceLibraryAdoptionTest](src/test/java/atf/libraries/governance/GovernanceLibraryAdoptionTest.java) | Selected Governance Kit, embedded POM and actual shared calls |

<a id="choose-the-gate-by-change"></a>

## Choose the gate by change

Run from a fresh owned Git staging checkout in TMP:

~~~powershell
mvn -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

Use the smallest affected gate while iterating and the required full gate before delivery. A missing required inventory or mandatory rule must fail; do not make a check conditional on a module disappearing.

<a id="test-change-control"></a>

## Find the policy owner

| Change under review | Contract and proof |
|---|---|
| An owner guide or diagram | [Documentation style](../docs/governance/practices/README_Atf_DocumentationBestPractices.md) and the [J2 diagram controls](src/test/java/atf/api/tests/governance/documentation/structure/J2DiagramContractTest.java) |
| Protected test sources | [Control registry](../docs/governance/ATF_Test_Changes_Baseline.md) binds exact paths, real Git base, expiry, reason and native proof. |
| Published library pair or coordinate | [Distribution policy](src/test/java/atf/api/tests/governance/distribution/README.md) and [Governance Kit adoption](../docs/governance/ATF_Governance_Library.md) |
| Configuration and provenance locations | [J2 documentation checks](src/test/java/atf/j2/governance/J2DocumentationGovernanceTest.java) reject missing moves, old duplicate locations and stale facts. |

## Local evidence review

The [LangGraph pilot](src/test/review/README.md) adds an explicit Node verification path for captured MOCK evidence. The [review contract](../docs/governance/ATF_Evidence_Review.md) explains what that pilot can qualify. Use the independent [feedback index](../docs/feedback/README.md) for open criteria.
