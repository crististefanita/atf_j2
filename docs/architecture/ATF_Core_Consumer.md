# Core consumption in J2

## At a glance

Core is a physical published dependency. J2 owns application requests and expectations; it does not rebuild Core source to satisfy its own bootstrap.

| Contract | Authority |
|---|---|
| Selected version and scopes | [Root POM](../../pom.xml) and published POMs |
| Binary and source identity | [Provenance](../../lib/library-provenance.json) |
| Consumer compatibility | Native library contract/integrity checks |
| Public usage | [Core guide](../../lib/README.Core.md) |

## Configuration

Discovery checks the current directory and config/ while walking parents. The [project YAML](../../config/atf.yaml) is the maintained configuration; a root compatibility copy would make precedence ambiguous.

## Substitution policy

Governance Kit selects Core C6. The qualified Console C3 and Mock M3 publications declare C5; the consumer admits only those exact C5-to-C6 tuples through the shared Maven compatibility rule.

An arbitrary owner/version combination is rejected. Published POM bytes and original producer records remain unchanged; consumer acceptance is recorded separately.
