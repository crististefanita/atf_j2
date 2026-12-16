<a id="governance-kit"></a>
# Governance Kit — shared rules, local policies

## At a glance

Governance Kit provides one implementation of portable documentation and source checks. The consuming project retains its inventory, explicit profile and JUnit tests that decide acceptance.

| Responsibility | Owner | Boundary |
|---|---|---|
| Algorithms, diagnostics and negative regressions | Library | No application rules |
| Modules, exceptions and additional requirements | Consumer | No copied algorithms |
| JUnit selection and execution evidence | Local wrapper | No implicit test discovery from a JAR |

## Integration

- Coordinate: `atf.api:atf-governance-kit:1.0.0-g20`; Java 21, with no JUnit runtime dependency.
- Neutral dependency `atf.api:atf-core:1.0.0-c6` supplies the existing lexical analysis. It is separate from any consumer-defined Core module.
- Declare the library in `test` scope. Use `compile` only for `src/main` adapters in a test-support module; do not ship it with the application.
- Keep the JAR/POM pair in `lib/`. Maven `validate` installs the actual POM with its dependencies; do not generate an empty POM.

<a id="publication-evidence"></a>
## Publication evidence

| Scope | Current evidence |
|---|---|
| Selected pair | [JAR g20](atf-governance-kit-1.0.0-g20.jar) · [POM g20](atf-governance-kit-1.0.0-g20.pom) |
| Producer qualification | [Package provenance](library-provenance.json) records the source seal and native result |
| Consumer acceptance | Original wrappers, profile and oracles execute separately |

The [library source](README.md#shared-library-source) provides the shared mechanisms. J2 verifies the loaded package and its own profile.

The separate Node toolkit runs project-reference checks. Its [local descriptor](../config/atf-documentation-tools.json) pins the archive, loader and manifest.

## Verifiable contract

A wrong root, empty required inventory or unexecuted mandatory rule ID must stop verification. Findings retain the rule code, path, line, observation, requirement and repair hint.

Local tests invoke shared rules and retain their negative fixtures. Add a project-specific rule explicitly; it must not replace the required shared rule set.

## Maintenance

See the [distribution and acceptance contract](../docs/governance/ATF_Governance_Library.md) for ownership, loaded-binary verification and evidence limits. Maintain algorithm changes and their regressions at the producer; product policies remain local.
