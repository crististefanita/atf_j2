# Eventuate laboratory recipe

## At a glance

The recipe reuses remote Kafka and starts explicitly owned resources. Choose the smallest route that answers your question.

| Route | What it can prove |
|---|---|
| Database only | The owned MySQL service can start. |
| Infrastructure probe | The probes can use real Kafka and MySQL with a synthetic business event. |
| Native application selection | A prepared Eventuate invocation produces original HTTP, Kafka and SQL evidence for the [publication gate](../docs/reporting/ATF_Publication_Gate.md). |

| Network path | Address and purpose |
|---|---|
| VM to Podman | 192.168.56.1:8888; existing lab API |
| VM to Kafka | 192.168.56.1:19092; distinct external bridge |
| Container to Kafka | atf-j2-kafka:29092 on the existing network |
| Container to SQL | atf-j2-eventuate-db:3306; SELECT-only atf_reader, no public host port |

## Reusable entry points

| Entry | Responsibility |
|---|---|
| [Profile](config/eventuate-live.json) | Pinned upstream commit, image digests, owner and memory limits |
| [Build](Build-EventuateApplication.ps1) | Exact upstream archive, Linux Gradle build and TMP hashes |
| [Start](Start-EventuateLive.ps1) | Owned database; optional application/CDC startup |
| [Readiness](Wait-EventuateApplication.ps1) | Read-only HTTP/CDC health and leader qualification within the existing startup budget |
| [Export](scripts/Export-EventuateRuntime.ps1) | Java runtime, explicit YAML and byte-exact manifest |
| [Probe](Run-EventuateAcceptance.ps1) | Small real Kafka/MySQL probe with a synthetic business event |
| [Offline components](tests/Test-EventuateSetupComponents.ps1) | Profile, memory gate and primary/secondary receipt failures |

Scripts run silently without elevation prompts or new windows. Provide a fresh TMP OutputDirectory for each command and retain its ATF_SETUP_RECEIPT. The scripts refuse foreign specifications and operate on explicitly owned resources.

## Incremental execution

~~~powershell
./atf-setup/Start-EventuateLive.ps1 -DatabaseOnly -OutputDirectory "$env:TEMP/atf-eventuate-db-<unique>"
./atf-setup/tests/Test-EventuateSetupComponents.ps1 -OutputDirectory "$env:TEMP/atf-eventuate-offline-<unique>"
~~~

Replace the placeholder with a fresh identifier.

<details>
<summary><strong>Run the infrastructure probe</strong></summary>

- Compile the consumer tests in TMP.
- Pass the original SurefireXml and a fresh OutputDirectory to Export-EventuateRuntime. It resolves the complete surefire.test.class.path.
- Pass the exported RuntimeDirectory and another fresh OutputDirectory to Run-EventuateAcceptance.

</details>

| Operation | Minimum available memory |
|---|---:|
| Upstream build | 1,800 MiB |
| Database only | 768 MiB |
| Small probe | 512 MiB |
| Complete application | 2,560 MiB |

The gate reads MemAvailable and refuses insufficient budget. Container limits do not guarantee every application/CDC combination fits. Never stop foreign containers to satisfy this gate.

## Report and application boundaries

[eventuate-report.yaml](config/eventuate-report.yaml) is exported as config/atf.yaml, included in hashes and passed explicitly. Assertions retain 240 characters and generic body capture 12,000. The infrastructure oracle compares exact identities/counts in both Extent/fallback; truncation or changed verdict fails acceptance.

- The receipt records the native execution verdict, artifact audit and application status separately. A completed SELECT retains its verdict at publication.
- Historical evidence covers the small infrastructure run. Each new run needs its own receipt, and STARTED_REQUIRES_READINESS still requires saga acceptance.
- [Open application criteria](../docs/feedback/runtime/ATF_Eventuate_Feedback.md) cover readiness, the pinned schema, individual and suite cases, and cleanup. [Host and VM setup](prerequisites/README_Remote_Host.md) explains networking and elevation. The [setup contract](../docs/execution/ATF_Setup_Contract.md) defines the operational boundary.

## Native application selections

Compile and install the affected reactor in an owned TMP checkout and private Maven repository.

| Step | Inputs | Retain |
|---|---|---|
| [Seal the runtime](Prepare-EventuateSelectionRuntime.ps1) | MavenHome, MavenRepository, original SurefireXml and fresh OutputDirectory | Compiled classes, dependencies, configuration and source identity |
| [Execute one selection](Run-RemoteEventuateSelection.ps1) | RuntimeDirectory, Selection, Renderer and fresh OutputDirectory | Original Surefire XML, log, HTML and report-owner sidecar after flush |
| [Qualify the originals](Review-EventuateSelection.ps1) | RuntimeDirectory, Selection and OriginalRunDirectory | Qualification result and, with PublicDirectory, whitelisted copies |

Use live-approved, live-insufficient, live-unknown or live-suite for the application. The mock-suite selection retains fixture provenance.

| Guardrail | Contract |
|---|---|
| Runtime capsule | Exact archive/manifest hashes and unchanged authored inputs; no cache-origin rewriting |
| Native runner | Fresh owned container, reviewed network and pinned JRE; no replacement or foreign process shutdown |
| Cleanup authority | [Explicit grants](scripts/Initialize-EventuateCleanup.ps1) after application tables exist; SELECT/DELETE on three tables |
| Negative readiness | Probe orders-unavailable points only the test's health endpoint at a closed loopback port; no service is stopped |
| Failure cleanup | Probe after-witness injects a test-side exception after real terminal Kafka and SQL capture; original native FAIL remains FAIL |

- The normal business budget remains 15 seconds and the read bound remains 2 seconds. Cleanup uses the existing read bound and preserves uncertain in-flight effects; it never broad-deletes a customer's data or replays POST.

- Set ATF_EVENTUATE_CLEANUP_PASSWORD locally to a private 20-128 character base64url value. Run Initialize-EventuateCleanup once the owned schema is ready to set the account password and grant the scoped permissions. Use the same value for LIVE selections and reconciliation.

- [Explicit owned-data reconciliation](Reconcile-EventuateOwnedData.ps1) takes RuntimeDirectory, OriginalRunDirectory and fresh OutputDirectory. It verifies the original failed run, observes exact identities within the existing read bound and writes a separate cleanup receipt; original XML/HTML and native FAIL remain unchanged.

- [Recover-EventuateApplication](scripts/Recover-EventuateApplication.ps1) is an explicit read-only recovery of a completed owned upstream build. It checks the pinned source tree, records any strict UTF-8 CRLF-only transformations and hashes the actual JARs; recovery is not a fresh reproducible compilation claim.
