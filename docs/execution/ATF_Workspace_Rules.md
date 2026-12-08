# ATF J2 workspace rules

## At a glance

J2 owns messaging and SQL consumer code. J0 owns the published platform mechanisms; compare J1/J8 practices selectively while preserving the explicit J2 deployment.

- Read the [synchronization protocol](ATF_Workspace_Synchronization.md) and [build process](ATF_Build_And_Execution_Safety.md) before delivery.
- Build and test in a fresh owned TMP Git staging directory. Retain generated output, Maven cache and receipts there.
- Compare source hashes before promotion and after readback. Reconcile concurrent edits instead of resetting or mirroring a checkout.
- Preserve existing processes and foreign resources. LIVE activity requires the explicit laboratory profile and ownership checks.
- Keep published JAR/POM pairs and current provenance in lib; keep configuration in config.
- Maintain package and module READMEs as current contracts. Original run evidence belongs in TMP and provenance.
- Keep source and native implementation regressions for shared libraries at J0. Consumer policy, adapters and native acceptance remain local.
- Component/E2E comparisons use the standard collapsible audit format; unit tests do not acquire that reporting obligation.

The root intentionally has no AGENTS.md. These project rules are linked from [the documentation index](../README.md).
