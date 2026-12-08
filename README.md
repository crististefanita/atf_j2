# ATF J2 — Eventuate, mesagerie și dovezi SQL

ATF J2 este un consumator Java 21/Maven pentru testarea contractelor API și de mesagerie Eventuate. Datele de test deterministe și citirile JDBC independente susțin rezultate de componentă care pot fi auditate. Traseele LIVE pregătite se aleg explicit.

## Pe scurt

- Codul aplicației stabilește rezultatele așteptate, corelarea și verdictul final.
- Core, Reporting, Console, Mock, Test Kit și Governance Kit sunt biblioteci publicate, întreținute de J0.
- Rezultatele native și HTML-ul original de la Extent sau de la motorul alternativ sunt dovezi distincte. Acceptarea curentă a sagăi cere dovezi ale execuției aplicației curente.

## Module locale

[POM-ul de la rădăcină](pom.xml) declară cinci module locale.

| Modul | Responsabilitate | Limită |
|---|---|---|
| [atf-sql](atf-sql/README.md) | Execuție JDBC cu limite și observații imuabile | Driverul și valorile de business așteptate aparțin consumatorului. |
| [atf-validation](atf-validation/README.md) | Validare reutilizabilă a răspunsurilor și schemelor | Contractele aplicației rămân în Eventuate. |
| [atf-setup](atf-setup/README.md) | Pregătirea explicită a infrastructurii și diagnosticare PowerShell | Pornirea și oprirea laboratorului aparțin scripturilor explicite, în afara ciclului Maven. |
| [atf-test-eventuate](atf-test-eventuate/README.md) | Scenarii Eventuate, adaptoare de transport și dovezi | Observațiile MOCK, încorporate și LIVE au proveniență distinctă. |
| [atf-tests](atf-tests/README.md) | Politici J2 și adaptoare native de guvernanță | Algoritmii comuni pentru documentație rulează din Governance Kit. |

## Fluxul dovezilor

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["Contractul dovezilor"]
        direction TB
    Expected["Așteptările cazului"] -->|definesc valorile necesare| Audit["Comparații înregistrate"]
    Input["MOCK sau LIVE explicit"] -->|produce observații| Facts["Fapte capturate"]
    Facts -->|furnizează valorile observate| Audit
    Audit -->|transmite rezultatele evaluate| Report["Extent / motor alternativ"]
    end
```

<details>
<summary><strong>Legendă — fapte și așteptări independente</strong></summary>

- Cazul stabilește valorile așteptate. Adaptoarele de transport și JDBC furnizează observațiile, iar rezultatul așteptat se stabilește independent de răspunsul lor.
- Comparațiile înregistrate evaluează o singură dată valorile complete. Raportarea preia rezultatul și păstrează cauza originală.
- Săgețile descriu fluxul dovezilor, iar POM-ul declară dependențele Maven. MOCK, H2 și aplicația LIVE au proveniență separată.

</details>

<details>
<summary><strong>Referințe — implementare și verificare</strong></summary>

- [Compoziția aplicației](atf-test-eventuate/src/main/java/atf/eventuate/reporting/ComponentReportRun.java)
- [Execuția SQL](atf-sql/src/main/java/atf/sql/execution/SqlExecutor.java)
- [Revizuirea dovezilor](docs/governance/ATF_Evidence_Review.md)

</details>

## Configurație și biblioteci

| Locație | Rol |
|---|---|
| [config/atf.yaml](config/atf.yaml) | Setări pentru API, validare, consolă și raportare. Fișierul este detectat atât dintr-un modul, cât și de la rădăcina proiectului. |
| [lib](lib/README.md) | Perechi fizice JAR/POM, ghiduri de integrare și manifestul actual de proveniență. |
| [config/provenance](config/provenance/README.md) | Identitatea imuabilă a importului istoric al sursei. Inventarul actual aparține reactorului Maven. |
| [Regulile spațiului de lucru](docs/execution/ATF_Workspace_Rules.md) | Pregătirea livrării, schimbările concurente și promovarea surselor. |

## Compilare și verificare

Rulați build-urile agentului dintr-un checkout Git temporar nou, rezervat execuției, în TMP.

```powershell
mvn -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateComponentSuite,EventuateSqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Comenzile pentru componente folosesc date de test și H2. Laboratorul LIVE se activează separat. [Testarea](docs/testing/ATF_Testing_Guide.md) descrie selecțiile și limitele lor.

## Documentație întreținută

[Documentația](docs/README.md) grupează contractele după responsabilitate. [Feedbackul](docs/feedback/README.md) păstrează criteriile deschise, iar rezultatele originale și fișele de livrare sunt păstrate separat de ghidurile întreținute.

[Strategia de testare](docs/ATF_TestingStrategy.md) distinge acceptarea deterministă, acceptarea infrastructurii și acceptarea aplicației.
