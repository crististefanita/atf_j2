# Configurare

## Pe scurt

Setare detine reutilizabile reutilizabile retete PowerShell retaine, configurare si chitante de infrastructura nativ. Maven inventariaza acest modul POM fara servicii de pornire, instalarea software-ului sau solicitarea de elevație. existente Podman si containere straine raman active.

| Limite | Punct de intrare |
|---|---|
| Condiții prealabile | [Unelte-gazdă](prerequisites/README.md) și [gazdă fizică/VM rețetă](prerequisites/README_Remote_Host.md) |
| Motor local/Kafka | [Configurare](Setup.ps1) și [profil local](config/local.json) |
| Podman la distanță | [Configurare-RemotePodman](Setup-RemotePodman.ps1) și [profil](config/remote-podman.json) |
| Kafka distant | [Configurare-RemoteKafka](Setup-RemoteKafka.ps1) și [profil](config/remote-kafka.json) |
| Laborator de aplicare | [Rețetă de eventuare](README_Eventuate.md) |
| Contracte offline | [Test -SetupContracts](tests/Test-SetupContracts.ps1) și [componente](tests/Test-SetupComponents.ps1) |

## Execuție silențioasă și probe

- Rulați instalarea prealabilă de la o sesiune PowerShell 7.4+ deja deschisă ca administrator.
- Dosarul ACLs nu ridică un proces.
- Scripturile nu invocă niciodată RunAs, ferestre deschise, schimbare politică de execuție sau repornirea Windows-ului.
- Privilegiile lipsă, repornirea necesară și motoarele eșuate se opresc cu un rezultat non-zero și diagnosticul TMP .

~~~powershell
./atf-setup/Setup.ps1 -InstallPrerequisites
~~~

După premise, executați fără comutator. [Colectarea statutului](scripts/Get-SetupStatus.ps1) înregistrări boot, WSL QXXQ și observațiile motorului. setup.json păstrează etapele eșuate și identifică munca care nu a funcționat niciodată.

## Podman la distanță de VM

[rețetă gazdă fizică](prerequisites/README_Remote_Host.md) deține versiunile înregistrate și adresele de rețea. Profilele selectează motorul în mod explicit.

~~~powershell
./atf-setup/Setup-RemotePodman.ps1
./atf-setup/tests/Test-RemotePodmanE2e.ps1
~~~

| Verificat | Ce trece |
|---|---|
| Conexiune numită | Obiectivul exact configurat este reutilizat sau creat atunci când lipsește. |
| Fum real | Containerul izolat de rețea este scos corect și -- curățarea rm este confirmată. |
| Repetabilitate | Două sonde independente de fum folosesc același motor selectat. Componentele offline acoperă motoarele greșite/root și conexiunile străine. |

## Furnizarea de servicii Kafka și acceptarea externă

~~~powershell
./atf-setup/scripts/Start-Kafka.ps1 -ConfigPath ./atf-setup/config/remote-kafka.json
./atf-setup/scripts/Test-Kafka.ps1 -ConfigPath ./atf-setup/config/remote-kafka.json -InternalOnly
./atf-setup/scripts/Test-KafkaExternal.ps1
./atf-setup/Setup-RemoteKafka.ps1
./atf-setup/tests/Test-RemoteKafkaE2e.ps1
~~~

| Etape | Dovezi necesare |
|---|---|
| Start | Imaginea prinsă, proprietar/specificație corespunzătoare, identitatea brokerului și disponibilitatea în secundele 60 |
| InternalOnly | Livrare Coraliată din recipientul CLI |
| Client extern Java | Verificat în hash JARs, metadatele corect publicitare, confirmarea producătorului și corelarea poziției/load-ului de consum |
| Acceptare în două runde | Aceeași identitate de broker și patru sonde interne/externe independente |

Furnizarea de folosește portul 8888. Metadatele Kafka externe și utilizarea datelor port 19092. Păstrați API acces atunci când configurarea Kafka.

## Verificarea și curățarea offline

~~~powershell
./atf-setup/tests/Test-SetupContracts.ps1
./atf-setup/tests/Test-SetupComponents.ps1
./atf-setup/tests/Test-RemotePodmanComponents.ps1
./atf-setup/tests/Test-RemoteKafkaComponents.ps1
~~~

Scripturile offline verifică sintaxa, configurarea, chitanțele și căile de refuz. Sonda Java independentă este în afara seturilor sursă Maven și are propriul [criteriul de acoperire](../docs/feedback/runtime/ATF_Setup_Feedback.md#setup-probe-coverage-85).

Reutilizarea și curățarea necesită o proprietate de potrivire explicită. [Criterii de configurare deschise](../docs/feedback/runtime/ATF_Setup_Feedback.md) păstrează durabilitatea API și conservarea original-failure. [Rețetă de eventuare](README_Eventuate.md) deține admiterea și executarea aplicației.
