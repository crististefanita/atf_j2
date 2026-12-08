# ATF platform libraries

## At a glance

J2 consumes six physical JAR/POM pairs. Java 21 and Maven resolve their declared transitive dependencies; the consumer does not rebuild producer source.

| Selected artifact | Guide | Responsibility |
|---|---|---|
| atf-core:1.0.0-c6 | [Core](README.Core.md) | Configuration, HTTP, JSON and lifecycle primitives |
| atf-reporting:1.0.0-j27 | [Reporting](README.Reporting.md) | Public evidence ports and Extent/fallback |
| atf-console:1.0.0-c3 | [Console](README.Console.md) | Configured console diagnostics |
| atf-mock:1.0.0-m3 | [Mock](README.Mock.md) | Deterministic finite HTTP fixtures |
| atf-test-kit:1.0.0-k6 | [Test Kit](README.TestKit.md) | Recorded comparisons and neutral JUnit lifecycle |
| atf-governance-kit:1.0.0-g19 | [Governance Kit](README.Governance.md) | Portable checks invoked by native consumer tests |

## Integration

From an owned TMP checkout, Maven validate installs each actual adjacent POM and JAR into the selected writable repository. Keep dependency scopes in each caller: main support uses compile; native test adapters use test. Reload the root Maven project in IntelliJ with the same JDK and repository.

~~~powershell
mvn -B -ntp -N validate
~~~

Never generate an empty published POM. [Core compatibility](../docs/architecture/ATF_Core_Consumer.md) permits only the explicitly qualified Console C3 and Mock M3 substitutions from declared Core C5 to selected C6.

## Identity and acceptance

- Keep exactly one selected pair per library, this index, six named guides and [library-provenance.json](library-provenance.json) directly in lib.
- The root POM selects versions. Provenance identifies binary hashes, producer inputs and the scope of each receipt.
- Published POM bytes are protected by .gitattributes. Native acceptance compares physical pairs, embedded POMs, loaded CodeSource and rejected mutations.
- Producer qualification is separate from consumer execution. A dependency declaration does not execute native producer tests from a JAR.
- [Historical source imports](../config/provenance/README.md) are not the current reactor inventory.

<a id="shared-library-source"></a>
<a id="source-and-feedback-ownership"></a>

## Source and feedback ownership

J0 owns Core, Reporting, Console, Mock, Test Kit and Governance Kit implementations and their native regressions. The [local manifest](library-provenance.json) records producer identity. [J2 library feedback](../docs/feedback/libraries/README.md) retains consumer acceptance and owner handoffs, without duplicating a producer backlog.
