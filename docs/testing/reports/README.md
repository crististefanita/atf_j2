# Rapoarte de testare J2

## Pe scurt

J2 păstrează separat probele de componentă, infrastructură și aplicație. [Strategia de testare](../../ATF_TestingStrategy.md) definește ce dovedește fiecare nivel.

| Nivel | Rulare | Rezultat | Dovezi |
| --- | --- | --- | --- |
| Componentă | Eventuate MOCK, 7 decembrie 2026 | 3 teste trecute | [Extent](eventuate-component-extent.html) · [Rezultate native](eventuate-components.json) |
| Componentă | Eventuate SQL pe H2, 7 decembrie 2026 | 3 teste trecute | [Extent](eventuate-sql-extent.html) · [Rezultate native](eventuate-components.json) |
| E2E Setup | Provisioning Podman remote, 7 decembrie 2026 | 2 runde trecute | [Recepția probei](podman-setup-e2e.json) |
| Integrare | Kafka și MySQL reale, 1 noiembrie 2026 | 14 comparații trecute | [Raport HTML original](infrastructure-2026-11-01.html) · [Recepție originală](infrastructure-2026-11-01.json) |
| E2E aplicație | Eventuate cu HTTP, Kafka, CDC și SQL | `NOT RUN` | [Suită și precondiții](#suita-e2e) |

Raportul de integrare a fost recuperat din rularea documentată în [dovada incrementului LIVE](../../ATF_SQL_Live_Verification.md#kafkamysql-reale-în-același-engine). Evenimentul este sintetic. Recepția consemnează o captură Kafka, două execuții SQL și aplicația `NOT_RUN`.

GitHub afișează fișierele HTML ca sursă. Descarcă fișierul HTML și deschide-l pentru a naviga prin faze și aserțiuni.

## Suita de componente

Rulează în staging JDK 21, din rădăcina sursei. Creează un director nou pentru dovezi.

```powershell
$reportDir = Join-Path ([IO.Path]::GetTempPath()) ("j2-eventuate-" + [guid]::NewGuid().ToString("N"))
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateComponentSuite,EventuateSqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.eventuate.report.directory=$reportDir" "-Datf.eventuate.report.renderer=EXTENT" test
```

Surefire scrie rezultatele native în `atf-test-eventuate/target/surefire-reports`. JSON-ul public reține identitățile testelor, rezultatele și amprentele fișierelor originale.

## Provisioning Podman

[Ghidul Setup](../../../atf-setup/README.md) descrie conexiunea și imaginea fixată. Rulează proba cu un profil local de conexiune pregătit pentru laborator.

```powershell
./atf-setup/tests/Test-RemotePodmanE2e.ps1
```

Cele două execuții verifică pornirea și curățarea containerelor temporare și reutilizarea conexiunii. Recepția publică exclude adresa privată a hostului.

## Suita E2E

[Laboratorul Eventuate](../../../atf-setup/README_Eventuate.md) documentează pornirea autorizată și readiness-ul. La verificarea din 7 decembrie 2026, brokerul și baza de date erau oprite, iar serviciile Orders, Customers și CDC lipseau. Verdictul aplicației rămâne `NOT RUN`.

Într-un laborator verificat, configurează endpoint-urile HTTP, brokerul și citirea MySQL independentă. Rulează de pe un client care vede rețeaua laboratorului, după confirmarea HTTP/CDC și a mappingului SQL. Configurația privată rămâne în mediul local.

```powershell
$reportDir = Join-Path ([IO.Path]::GetTempPath()) ("j2-eventuate-live-" + [guid]::NewGuid().ToString("N"))
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateLiveE2eSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.eventuate.live.enabled=true" "-Datf.eventuate.report.directory=$reportDir" "-Datf.eventuate.report.renderer=EXTENT" test
```

Suita acoperă aprobarea, creditul insuficient și clientul necunoscut. Admiterea cere trei execuții native efective și dovada efectelor persistente pe fiecare caz.
