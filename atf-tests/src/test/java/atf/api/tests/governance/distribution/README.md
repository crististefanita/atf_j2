# Adaptoare pentru guvernanța distribuției

## Pe scurt

Aceste politici native rezolvă sursa sau implementarea binară a unui consumator înainte de verificarea obiectivelor privind proprietatea și documentația. Un consumator binar utilizează perechea și proveniența publicate fizic; lipsa sursei nu este un succes implicit.

## Inspectează desfășurarea

| Responsabilitate | Responsabil | Dovadă nativă |
|---|---|---|
| Clasifică implementarea sursei locale sau binară | [GovernanceDeployment](GovernanceDeployment.java) | [Mutații de implementare](GovernanceDeploymentTest.java) |
| Rezolvarea contractului de consum al raportării | [ReportingGovernanceSurface](ReportingGovernanceSurface.java) | [Testele de suprafață cu raportare](ReportingGovernanceSurfaceTest.java) |
| Rezolvarea contractului de consum al Core | [CoreGovernanceSurface](core/CoreGovernanceSurface.java) | [Încercări la suprafața centrală](core/CoreGovernanceSurfaceTest.java) |

- Admite binare folosind root POM fapte, proveniența curentă și fizic JAR/POM pereche. Metadate și mutații octet exercita căile de refuz.
- Păstrați cartografiile de cale producător pensionat explicit și link-ul la ghidurile actuale. Algoritmele bibliotecii partajate aparțin J0.

## Verificare

Selectați cele trei teste de mai sus într-un TMP proprietate checkout, apoi executați [întreaga poartă](../../../../../../../../README.md#choose-the-gate-by-change). Rezolvați desfasurari binare de la perechea publicată.
