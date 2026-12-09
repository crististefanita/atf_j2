# Documentation — evidence still missing

## At a glance

Current ownership, thematic navigation, English style, relocated configuration/provenance and version/module facts are executable consumer contracts. Shared Markdown rules run through Governance Kit. Stable decisions belong in [governance](../../governance/ATF_Governance_Library.md), rather than completed TODOs.

<a id="j2-gov-provenance"></a>

## J2-GOV-PROVENANCE

**Priority: 75/100. Owner: historical import evidence.** The original manifest identifies 170 source hashes. A prior reconstruction found 168 exact original source bytes; AuditedAssertions.java and AuditedAssertionsTest.java still require their exact historical source.

The unchanged [historical manifest](../../../config/provenance/platform-provenance.json) is now separate from [current binary identity](../../../lib/library-provenance.json). Current sources are not expected to remain frozen at a pre-library snapshot. Checking archive identity does not establish possession of all 170 historical source objects.

**Closure**

- Locate an immutable original snapshot and verify each recorded source byte, including the two missing objects.
- Preserve base/hash identity and distinguish unavailable proof from mismatch.
- Do not replace historical expected hashes with current source or claim closure from the manifest checksum alone.

## Review limits

Use the [documentation review contract](../../governance/practices/README_Atf_DocumentationBestPractices.md#review) for structural and semantic checks. The criteria on this page track the remaining evidence gaps.

## J2-REVIEW-COVERAGE-126

**Priority: 65/100. Owner: J2 captured-evidence consumer.**

The [review package](../../../atf-test-eventuate/src/main/java/atf/eventuate/review/README.md) admits captured API, convergence, message and suite selections through independent profiles and original XML. SQL and LIVE bundles remain outside the pilot. The [LIVE publication gate](../../reporting/ATF_Publication_Gate.md) supplies independent application and artifact profiles.

- Extend admission only when an original selected SQL/LIVE bundle has a case-owned profile, exact native identities and negative mutations.
- Prove unchanged source/runtime/evidence parity, original FAIL preservation and changed-input refusal for every added case.
- Keep concurrent resume and crash-before-result recovery outside any exactly-once claim unless a durable atomic protocol is implemented and tested. The existing verifier remains read-only.

**Closure:** each added case passes original Extent/fallback parity and independent refusal probes without rerunning business operations. Application saga acceptance still requires its own live execution.

## J2-PACKAGE-COHESION-20261209

The reactor ownership test now calls the published J0 rule over declared Java packages in production and test source sets. Five focused tests passed. A ninth file under the previously omitted validation module produced the expected package diagnostic.
