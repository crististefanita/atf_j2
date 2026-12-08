# Arhitectura ATF J2

## Pe scurt

Reactorul declară exact 5 module locale. Eventuate reunește observațiile independente și așteptările definite de aplicație. Platforma publicată furnizează mecanismele reutilizabile.

| Limite | Responsabil | Verificare |
|---|---|---|
| Execuție JDBC cu limite și observații imuabile | [atf-sql](../../atf-sql/README.md) | Testele native ale modulului și politica explicită a reactorului J2 |
| Validarea răspunsului și schemarei reutilizabile | [atf-validation](../../atf-validation/README.md) | Testele modulului nativ și politica explicită a reactorului J2 |
| Explicit PowerShell previzionare și diagnostice | [atf-setup](../../atf-setup/README.md) | Testele modulului nativ și politica explicită a reactorului J2 |
| Scenarii de eveniment, adaptoare de transport și dovezi | [atf-test-eventuate](../../atf-test-eventuate/README.md) | Testele modulului nativ și politica explicită a reactorului J2 |
| Politici J2 și ambalaje de guvernanță nativă | [atf-tests](../../atf-tests/README.md) | Testele modulului nativ și politica explicită a reactorului J2 |

## Timpul de execuție și dovezile

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    subgraph Boundary["Fluxul de date"]
        direction TB
    HTTP["Observare HTTP"] -->|Se corelează cu| Case["Evenimentul"]
    Kafka["Poziții Kafka"] -->|corelat cu| Case
    SQL["Independent JDBC"] -->|efecte de aprovizionare| Case
    Case -->|evaluează| Kit["Comparații înregistrate"]
    Kit -->|proiecte prin| Ports["Porturi de raportare"]
    end
```

<details>
<summary><strong>Legendă — proprietate și probe</strong></summary>

- Adaptoarele de aplicare păstrează corelația, valorile așteptate și politica de citire/mutare.
- SQL deține o execuție limitată JDBC ; mapper-ul aplicației deține schema sa.
- Fixările, traficul sintetic de infrastructură și aplicarea LIVE rămân de distins.

</details>

<details>
<summary><strong>Referințe — surse contractuale</strong></summary>

[Participă la proprietate](../../atf-test-eventuate/README.md) · [Proprietate SQL](../../atf-sql/README.md) · [Limitele bibliotecii](../../lib/README.md).

</details>

## Eventuate direcția dependenței

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    Eventuate["Eveniment principal"] -->|HTTP și configurare| Core["Central JAR"]
    Eventuate -->|Transport finit| Mock["Mock JAR"]
    Eventuate -->|porturi publice de publicare| Reporting["Raportarea JAR"]
    Eventuate -->|JDBC independent citește| SQL["Modul SQL"]
    Eventuate -.->|validarea cu scop de încercare| Validation["Modul de validare"]
    Eventuate -.->|ciclul de viață al auditului cu scop de testare| Kit["Kit de testare JAR"]
```

<details>
<summary><strong>Legendă — dependențe principale și de testare</strong></summary>

- Săgețile solide sunt dependențe directe principale ale Eventuat. Săgețile înfundate sunt dependențele sale cu scop de testare; desenul nu introduce o dependență între nodurile de destinație.
- Evenimentul detine schema de aplicatie si asteptari. SQL principal foloseste JDK, în timp ce driver-ul său și de a raporta suport sejur cu apelant sau teste native.
- Modulul separat de teste invocă Kitul de Guvernare în domeniul de aplicare al testului. Configurarea rămâne un modul explicit POM/scriptor fără un cârlig de alimentare Maven.

</details>

<details>
<summary><strong>Referințe — punerea în aplicare și verificarea</strong></summary>

- [Eveniment POM](../../atf-test-eventuate/pom.xml)
- [SQL POM](../../atf-sql/pom.xml)
- [Teste POM](../../atf-tests/pom.xml)

</details>

## Domeniul de aplicare al dependenței

- SQL utilizează principalele JDK; H2 și suportul de raportare sunt sondate.
- Evenimentul principal compune Core, Mock, Reporting, SQL și Kafka. MySQL este un driver de funcționare; corpuri native și JUnit rămân sonda de testare.
- Kit de guvernanță este testat-scoped în atf-tests. J2 păstrează propriile module necesare, inventare, cazuri și decizii de acceptare.
- Setarea are ambalaj POM și scripturi explicite, fără cârlig de aprovizionare Maven.

<details>
<summary><strong>Module excluse din domeniul consumatorilor</strong></summary>

| Consumator | `compile` | `test` |
|---|---|---|
| Shop | lipsește | lipsește |
| AutoEx | lipsește | lipsește |

J2 nu are nici un modul de navigare sau dependență de Playwright. Inspecția browser-ului HTML generată este o activitate de revizuire externă.

</details>

## Identitatea curentă

[POM](../../pom.xml), [proveniență binară](../../lib/library-provenance.json) și [domeniul de aplicare](ATF_J2_Scope.md) sunt inventarele autorizate. Hashele istorice de copiere a sursei sunt reținute separat în [configurare/revenire](../../config/provenance/README.md).

## Contextul cererii și al publicării

| Întrebare | Citiți mai întâi |
|---|---|
| Ce trebuie să fie gata înainte de o afacere POST? | [Compoziția LIVE](../../atf-test-eventuate/src/main/java/atf/eventuate/live/README.md) și inventarul său preliminar numai pentru citire |
| Cine poate elimina datele testelor? | [Deținută de curățare JDBC](../../atf-test-eventuate/src/main/java/atf/eventuate/live/cleanup/JdbcOwnedCleanup.java), după efecte terminale corelate |
| Unde sunt autorii așteptărilor privind aplicarea? | [Controalele cazurilor LIVE](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/e2e/support/LiveOrderChecks.java) și profiluri independente de publicare în partea de testare |
| Cum sunt legate XML și HTML nativ? | [Poarta de publicare a consumatorilor](../reporting/ATF_Publication_Gate.md), chitanțe private și readback alb-listat |
| Cum sunt acceptate rapoartele și dovezile private păstrate? | [Catalogul de dovezi](../testing/ATF_Evidence_Catalog.md), cu o identitate pe selecție și randator |
| Cum funcționează un VM împotriva serviciilor interne? | [Setare explicită și timp de rulare sigilat](../../atf-setup/README_Eventuate.md), fără schimbarea motorului sau reluarea unei mutații |

Fabrica de productie LIVE deschide numai clienti reali. Porturi controlate si defectiuni deliberate de laborator real-laborator raman contracte explicite de testare-side cu provenienta distincta de dovezi.
