# Distribution governance adapters

## At a glance

These native policies resolve a consumer's source or binary deployment before checking ownership and documentation targets. A binary consumer uses the physical published pair and provenance; missing source is not an implicit success.

## Inspect the deployment

| Responsibility | Owner | Native proof |
|---|---|---|
| Classify local source or binary deployment | [GovernanceDeployment](GovernanceDeployment.java) | [Deployment mutations](GovernanceDeploymentTest.java) |
| Resolve Reporting's consumer contract | [ReportingGovernanceSurface](ReportingGovernanceSurface.java) | [Reporting surface tests](ReportingGovernanceSurfaceTest.java) |
| Resolve Core's consumer contract | [CoreGovernanceSurface](core/CoreGovernanceSurface.java) | [Core surface tests](core/CoreGovernanceSurfaceTest.java) |

- Admit binaries using root POM facts, current provenance and the physical JAR/POM pair. Metadata and byte mutations exercise the refusal paths.
- Keep retired producer-path mappings explicit and link to current guides. Shared library algorithms belong to J0.

## Verification

Select the three tests above in an owned TMP checkout, then run the [whole gate](../../../../../../../../README.md#choose-the-gate-by-change). Resolve binary deployments from the published pair.
