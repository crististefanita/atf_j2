# Rapoarte de testare J2 publicate

## Pe scurt

Aceste rapoarte documentează anumite execuții de componentă și infrastructură. [Strategia de testare](../../ATF_TestingStrategy.md) explică limitele dovezilor. [Catalogul dovezilor](../ATF_Evidence_Catalog.md) descrie criteriile curente de acceptare și publicare.

| Nivel | Execuție consemnată | Rezultat | Fișiere |
|---|---|---|---|
| Componentă | Eventuate MOCK, 7 decembrie 2026 | 3 teste trecute | [Extent](eventuate-component-extent.html) · [Rezultate native](eventuate-components.json) |
| Componentă | Eventuate SQL pe H2, 7 decembrie 2026 | 3 teste trecute | [Extent](eventuate-sql-extent.html) · [Rezultate native](eventuate-components.json) |
| E2E pentru configurare | Configurare Podman la distanță, 7 decembrie 2026 | 2 runde reușite | [Fișa probei](podman-setup-e2e.json) |
| Integrare | Kafka și MySQL reale, 1 noiembrie 2026 | 14 comparații trecute | [Raportul HTML original](infrastructure-2026-11-01.html) · [Fișa originală](infrastructure-2026-11-01.json) |

## Citirea dovezilor

- Proba de infrastructură a folosit un eveniment sintetic. Fișa consemnează o captură Kafka, două execuții SQL și starea aplicației `NOT_RUN`.
- Proba Podman la distanță a verificat pornirea și curățarea containerelor temporare, precum și reutilizarea conexiunii.
- Descărcați HTML-ul original și deschideți-l local pentru a inspecta fazele și aserțiunile. Consultați fișele JSON pentru identitatea execuțiilor și limitele rezultatelor.

## Acceptarea curentă a aplicației

[Ghidul laboratorului Eventuate](../../../atf-setup/README_Eventuate.md) definește verificările de disponibilitate și selecțiile native. [Condițiile de publicare](../../reporting/ATF_Publication_Gate.md#validated-cohort) consemnează cohorta calificată separat în laboratorul pregătit.
