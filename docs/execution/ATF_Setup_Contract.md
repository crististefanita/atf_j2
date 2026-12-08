# Setup ownership and laboratory boundaries

## At a glance

Setup provides explicit PowerShell recipes. Maven validates source contracts and never provisions a broker or application implicitly.

| Surface | Contract |
|---|---|
| Local/remote engine | Explicit connection and owned resource identity |
| Kafka | Pinned recipe, readiness and correlated producer/consumer probe |
| Eventuate | Separate database-only and application startup scopes |
| Receipts | Actual executed stages, original failure and NOT_RUN boundaries |

## Physical host and guest

The guest can act as a Podman remote client while the physical host owns the engine. Host-only API and Kafka forwarding are different routes; guest loopback is not the physical host.

[Remote setup](../../atf-setup/prerequisites/README_Remote_Host.md) owns those steps. The active profile owns exact endpoints and firewall expectations.

## Resource policy

- Memory admission uses the available engine budget; it does not evict other workloads.
- Repeat startup verifies identity and configuration before reuse.
- A successful synthetic event or SELECT is distinct from service/CDC/saga acceptance.
- Host restart durability and receipt failure handling retain separate [open criteria](../feedback/runtime/ATF_Setup_Feedback.md).
