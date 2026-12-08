# Condiții prealabile pentru găzduire

## Pe scurt

Java 21/Maven servi ATF construiește; PowerShell 7.4+ și Podman servi configurare. Versiuni și profile motor provin din [configurare](../config/local.json), mai degrabă decât a indicat starea de instalare. Maven nu instalează aceste instrumente.

| Precondiție | Verificarea și proprietarul |
|---|---|
| Java 21 / Maven | Java --versiune și mvn --versiune; independent de imaginea JRE |
| Client Podman | [Instalare- Podman](Install-Podman.ps1), instalator oficial selectat și verificare versiune fizică |
| WSL2 local | [Activează- Wsl](Enable-Wsl.ps1), Pachet/fetures Windows fără repornire automată |
| Motor fără rădăcini local | [Inițializează-Podman](Initialize-Podman.ps1), conexiune explicită și informații reale podman |
| Motor fără rădăcini la distanță | [Inițializează-RemotePodman](Initialize-RemotePodman.ps1), profil separat fără oaspete WSL2 |
| Gazda fizică și oaspete | [Rețetă la distanță](README_Remote_Host.md), separat API și Kafka forwarding |
| Diagnosticare VirtualBox | [Colecționar unic de citire](Get-VirtualBoxHostStatus.ps1), executat pe gazda fizica |

## Limite operaționale

Instalarea necesită un proces PowerShell deja ridicat. Scripturile creează nici UAC prompts și nu slăbiți TLS, schimbarea politicii de execuție sau repornirea gazdei. O cerință de repornire este menținută ca o condiție prealabilă eșuată până când statul gazdă se schimbă.

Un steag binar instalat, CPU capability sau wsl de succes --status nu certifică un motor utilizabil. [Colectarea statutului](../scripts/Get-SetupStatus.ps1) înregistrează dovezi legate de boot-cor-aferent; sonda de informații nativ podman stabilește disponibilitatea motorului.

- Oaspetele WSL2 are nevoie de virtualizare cu cuiburi expuse de hipervizorul fizic.
- Traseul de la distanță explicită utilizează motorul gazdei fizice; nu pretinde a repara virtualizarea oaspeților.
- Conexiunea/fumul nu necesită sesiunea de administratori atunci când clientul există deja.
