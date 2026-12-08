# Physical host and Windows VM — remote laboratory

## At a glance

The working model runs WSL2/Podman on physical Windows and the ATF client inside the VirtualBox guest. It avoids dependence on nested guest virtualization. These addresses describe the recorded lab; verify actual addresses before applying a profile.

| Surface | Endpoint and purpose |
|---|---|
| Windows VM | 192.168.56.101; client, Java probes and PowerShell |
| Physical host API | tcp://192.168.56.1:8888; provisioning and inspection |
| Physical host Kafka | 192.168.56.1:19092; external metadata and messages |
| Kafka host listener | 127.0.0.1:19092, bridged explicitly to the host-only address |

## Physical host and guest routes

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["Physical host and guest VM"]
        direction TB
    VM["Windows VM client"] -->|Podman API :8888| API["Physical host API bridge"]
    API -->|provision and inspect| Engine["WSL2 rootless Podman"]
    Engine -->|owns container| Broker["Kafka broker"]
    VM -->|Kafka :19092| KafkaRoute["Physical host Kafka bridge"]
    KafkaRoute -->|forward to host localhost| Broker
    end
```

<details>
<summary><strong>Legend — two independent network paths</strong></summary>

- The engine runs on physical Windows through WSL2. The guest uses a remote client; this route does not require nested WSL2 inside the VM.
- API port 8888 handles provisioning/inspection. Kafka port 19092 carries external metadata and messages; configuring Kafka must preserve working API access.
- Addresses and restrictions belong to the explicit profile and physical-host recipe. Guest connectivity does not certify host firewall ownership or restart persistence.

</details>

<details>
<summary><strong>References — implementation and verification</strong></summary>

- [Remote Podman profile](../config/remote-podman.json)
- [Remote Kafka profile](../config/remote-kafka.json)
- [Physical bridge](Configure-KafkaHostAccess.ps1)
- [External Java probe](../scripts/Test-KafkaExternal.ps1)

</details>

## Setup order

1. On physical Windows, verify WSL2 and the actual Linux distribution hosting the engine.
2. In that distribution, verify rootless Podman and the API route from Windows.
3. Keep the guest NAT adapter for internet; enable a separate VirtualBox host-only adapter.
4. From the VM, run Setup-RemotePodman and its container probe.
5. From the VM, start Kafka with the remote profile and verify internal delivery.
6. On physical Windows, configure the owned Kafka bridge/firewall in an already elevated PowerShell session.
7. From the VM, verify the external Java client and both complete remote Kafka rounds.

## Physical host preflight

~~~powershell
wsl --status
wsl --list --verbose
wsl --distribution '<actual-engine-distribution>' --exec podman info --format json
~~~

Do not assume the distribution is Ubuntu: the remote API did not identify its name. The recorded engine was Linux amd64/rootless 5.7.0 and the guest client 5.8.3. The API service runs on Linux; a remote Windows client does not create it.

Verify the guest address before limiting firewall rules. A host path or TMP directory from the VM does not automatically exist on physical Windows. Transfer sources or the explicit exported launcher yourself.

## Guest commands before the bridge

From an owned TMP checkout:

~~~powershell
./atf-setup/Setup-RemotePodman.ps1
./atf-setup/scripts/Start-Kafka.ps1 -ConfigPath ./atf-setup/config/remote-kafka.json
./atf-setup/scripts/Test-Kafka.ps1 -ConfigPath ./atf-setup/config/remote-kafka.json -InternalOnly
./atf-setup/scripts/Export-KafkaHostAccess.ps1
~~~

Start uses the Podman API and does not require the Kafka guest port. InternalOnly checks container CLI delivery and leaves external reachability unproven. The remote profile advertises 192.168.56.1:19092, rather than guest localhost.

## Configure Kafka access on physical Windows

Copy the Setup directory preserving structure, or transfer the exported standalone launcher. It includes verified sources/profile and does not download replacements. In PowerShell 7.4+ already opened as administrator on the physical host, choose one form:

~~~powershell
./atf-setup/prerequisites/Configure-KafkaHostAccess.ps1
# Alternative: the transferred standalone launcher
./Run-KafkaHostAccess.ps1
~~~

| Check | Required behavior |
|---|---|
| Preflight | Refuse guest execution, missing host address, foreign routes and conflicting listeners |
| Bridge | Only 192.168.56.1:19092 to 127.0.0.1:19092 |
| Firewall | Only TCP at local .1 from guest .101, with owner description |
| Repeated execution | Reuse an identical owned route; refuse implicit replacement/adoption |
| Receipt | TMP host-kafka-access.json and logs; host PASS does not certify guest metadata |

Do not remove the existing Podman :8888 route while configuring Kafka. Provisioning depends on it. Access denied requires an elevated physical-host process; neither folder permissions nor guest control provides that elevation.

## Final acceptance from the VM

~~~powershell
./atf-setup/scripts/Test-KafkaExternal.ps1
./atf-setup/Setup-RemoteKafka.ps1
./atf-setup/tests/Test-RemoteKafkaE2e.ps1
~~~

The Java probe verifies advertised metadata before creating a topic or publishing. Pinned client JARs come from the selected Kafka image and are hash-checked. Two full rounds require broker reuse, independent messages and matching producer/consumer positions.

## Diagnosis and remaining limits

| Observation | Next check |
|---|---|
| Guest WSL2 unavailable | Use the explicit remote route; verify the physical engine |
| API TCP connects but resets | Check the Linux service and API forwarding destination |
| Internal Kafka passes, external fails | Check physical localhost, portproxy, host-only IP and firewall |
| Metadata advertises localhost | Refuse publication and repair the selected advertised listener |
| Different existing route | Retain diagnostics; review ownership explicitly |

- The lab operator restricts access to the current TCP route, which uses neither TLS nor authentication. Verify guest connectivity, host firewall metadata and restart persistence separately.
- [The transport criterion](../../docs/feedback/runtime/ATF_Setup_Feedback.md#setup-remote-transport-84) requires a reproducible authenticated route before expanding access. Keep the existing API route available until its replacement is validated.
