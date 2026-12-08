# Host prerequisites

## At a glance

Java 21/Maven serve ATF builds; PowerShell 7.4+ and Podman serve Setup. Versions and engine profiles come from [configuration](../config/local.json), rather than inferred installation state. Maven does not install these tools.

| Prerequisite | Verification and owner |
|---|---|
| Java 21 / Maven | java --version and mvn --version; independent of the image JRE |
| Podman client | [Install-Podman](Install-Podman.ps1), selected official installer and physical version check |
| Local WSL2 | [Enable-Wsl](Enable-Wsl.ps1), Windows package/features with no automatic restart |
| Local rootless engine | [Initialize-Podman](Initialize-Podman.ps1), explicit connection and real podman info |
| Remote rootless engine | [Initialize-RemotePodman](Initialize-RemotePodman.ps1), separate profile without guest WSL2 |
| Physical host and guest | [Remote recipe](README_Remote_Host.md), separate API and Kafka forwarding |
| VirtualBox diagnostics | [Read-only collector](Get-VirtualBoxHostStatus.ps1), executed on the physical host |

## Operational boundary

Installation requires an already elevated PowerShell process. Scripts create no UAC prompts and do not weaken TLS, change execution policy or restart the host. A restart requirement is retained as a failed prerequisite until the host state changes.

An installed binary, CPU capability flag or successful wsl --status does not certify a usable engine. [Status collection](../scripts/Get-SetupStatus.ps1) records boot-correlated evidence; the native podman info probe establishes engine readiness.

- Guest WSL2 needs nested virtualization exposed by the physical hypervisor.
- The explicit remote route uses the physical host's engine instead; it does not claim to repair guest virtualization.
- Connection/smoke requires no administrator session when the client already exists.
