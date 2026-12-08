# Setup — explicit laboratory provisioning

## At a glance

Setup owns reusable silent PowerShell recipes, configuration and native infrastructure receipts. Maven inventories this POM module without starting services, installing software or requesting elevation. Existing Podman and foreign containers stay active.

| Boundary | Entry point |
|---|---|
| Prerequisites | [Host tools](prerequisites/README.md) and [physical host/VM recipe](prerequisites/README_Remote_Host.md) |
| Local engine/Kafka | [Setup](Setup.ps1) and [local profile](config/local.json) |
| Remote Podman | [Setup-RemotePodman](Setup-RemotePodman.ps1) and [profile](config/remote-podman.json) |
| Remote Kafka | [Setup-RemoteKafka](Setup-RemoteKafka.ps1) and [profile](config/remote-kafka.json) |
| Application laboratory | [Eventuate recipe](README_Eventuate.md) |
| Offline contracts | [Test-SetupContracts](tests/Test-SetupContracts.ps1) and [components](tests/Test-SetupComponents.ps1) |

## Silent execution and evidence

- Run prerequisite installation from a PowerShell 7.4+ session already opened as administrator.
- Folder ACLs do not elevate a process.
- Scripts never invoke RunAs, open windows, change execution policy or restart Windows.
- Missing privileges, required restart and failed engines stop with a nonzero result and TMP diagnostics.

~~~powershell
./atf-setup/Setup.ps1 -InstallPrerequisites
~~~

After prerequisites, run without the switch. [Status collection](scripts/Get-SetupStatus.ps1) records boot, WSL and engine observations. setup.json retains failed stages and identifies work that never ran.

## Remote Podman from the VM

The [physical host recipe](prerequisites/README_Remote_Host.md) owns the recorded versions and network addresses. Profiles select the engine explicitly.

~~~powershell
./atf-setup/Setup-RemotePodman.ps1
./atf-setup/tests/Test-RemotePodmanE2e.ps1
~~~

| Check | What passes |
|---|---|
| Named connection | The exact configured endpoint is reused or created when missing. |
| Real smoke | The pinned network-isolated container exits correctly and --rm cleanup is confirmed. |
| Repeatability | Two independent smoke probes use the same selected engine. Offline components cover wrong/rootful engines and foreign connections. |

## Kafka provisioning and external acceptance

~~~powershell
./atf-setup/scripts/Start-Kafka.ps1 -ConfigPath ./atf-setup/config/remote-kafka.json
./atf-setup/scripts/Test-Kafka.ps1 -ConfigPath ./atf-setup/config/remote-kafka.json -InternalOnly
./atf-setup/scripts/Test-KafkaExternal.ps1
./atf-setup/Setup-RemoteKafka.ps1
./atf-setup/tests/Test-RemoteKafkaE2e.ps1
~~~

| Stage | Required evidence |
|---|---|
| Start | Pinned image, matching owner/specification, broker identity and readiness within 60 seconds |
| InternalOnly | Correlated delivery from the container CLI |
| External Java client | Hash-checked JARs, correct advertised metadata, producer acknowledgement and matching consumer position/payload |
| Two-round acceptance | Same broker identity and four independent internal/external probes |

Provisioning uses port 8888. External Kafka metadata and data use port 19092. Preserve API access when configuring Kafka.

## Offline verification and cleanup

~~~powershell
./atf-setup/tests/Test-SetupContracts.ps1
./atf-setup/tests/Test-SetupComponents.ps1
./atf-setup/tests/Test-RemotePodmanComponents.ps1
./atf-setup/tests/Test-RemoteKafkaComponents.ps1
~~~

The offline scripts check syntax, configuration, receipts and refusal paths. The standalone Java probe is outside Maven source sets and has its own [coverage criterion](../docs/feedback/runtime/ATF_Setup_Feedback.md#setup-probe-coverage-85).

Reuse and cleanup require explicit matching ownership. [Open setup criteria](../docs/feedback/runtime/ATF_Setup_Feedback.md) retain API durability and original-failure preservation. The [Eventuate recipe](README_Eventuate.md) owns application admission and execution.
