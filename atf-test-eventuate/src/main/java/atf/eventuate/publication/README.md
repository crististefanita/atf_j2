# Eventuate publication qualification

## At a glance

This package qualifies original Surefire XML, captured facts and HTML after execution. J2 owns application expectations and qualification. J0 owns Extent and fallback rendering.

| Entry | Responsibility |
|---|---|
| [RunIdentity](RunIdentity.java) | Nonsecret pre-dispatch UUID, revision, dirty-source seal, selection, profile and renderer |
| [RunAudit](RunAudit.java) | Private captured-facts sidecar written only after report close |
| [PublicationGate](PublicationGate.java) | Native XML, identity, independent report profile and disclosure checks |
| [LivePublicationFacts](LivePublicationFacts.java) | Independent HTTP, customer/order Kafka, SQL and cleanup correlation |
| [PublicDossier](PublicDossier.java) | Whitelisted receipt, unchanged qualified HTML, input recheck and copy readback |

## Diagnose a refusal

| What the gate observes | Meaning for review |
|---|---|
| Original native FAIL and a conformant failure report | Native FAIL remains visible. Report audit can pass, and publication stays BLOCKED. |
| Valid run identity, unready lab and zero business dispatches | Application NOT_RUN. Retain the original execution result and readiness evidence. |
| Fixture or synthetic infrastructure evidence presented as LIVE | Application evidence is insufficient. Real correlations must come from the selected invocation. |
| READY with unchanged qualified inputs | PublicDossier copies only original report.html and the whitelist receipt, then reads them back. |

Keep original XML, captured facts, environment properties and logs in the private run directory.

## Ownership and use

The [test-side command](../../../../../test/java/atf/eventuate/tests/support/publication/EventuatePublicationCommand.java) owns case identities and business expectations. [Publication contracts](../../../../../test/java/atf/eventuate/tests/unit/publication/PublicationGateContractTest.java) check refusal controls. The [operator protocol](../../../../../../../docs/reporting/ATF_Publication_Gate.md) shows the native-to-public evidence flow.
