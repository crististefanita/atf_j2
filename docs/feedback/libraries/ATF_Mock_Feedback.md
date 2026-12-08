# Mock — library acceptance handoff

## At a glance

Shared Mock implementation/native tests belong to J0. [Published usage](../../../lib/README.Mock.md) retains strict JSON fixtures and exact numeric matching. J2 keeps business transport expectations and artifact adoption.

## MOCK-FAULT-SCRIPT-111

**Priority: 78/100. Owner: J0 generic mechanism; J2 domain fixtures.** Finite transport-script extraction is still a proposal. TerminalFailureFixtures and ConvergenceFailureFixtures retain their Eventuate acceptance responsibilities.

- Any generic primitive must preserve both consumer matrices on the physical JAR.
- Do not move saga, OrderContract or SQL expectations into Mock.
- Prove exhausted/missing route, wrong identity, ordering and publication failure before replacing fixtures.
- Offline transport evidence is separate from broker acceptance.
