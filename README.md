# ATF J2 — Eventuate, Kafka și framework de mesagerie · WIP

[Bibliotecile comune](lib/README.md) au codul și feedback-ul în J0; aici păstrăm adaptoarele și acceptanța domeniului.

J2 compune teste Eventuate cu transport MOCK și infrastructură Kafka configurată
prin scripturi. Reporting este biblioteca J20 distribuită ca JAR/POM; sursa și
regresiile generice au owner în J0.

## ATF Java — prezentare executivă

Ținta este un framework de testare pentru cozi Kafka, cu un singur modul de test și Setup PowerShell în Podman. Există trei componente MOCK și trei SQL embedded Eventuate, plus biblioteca SQL generică și cinci invocări componente proprii. Observerul Kafka și citirile MySQL sunt probate real; aplicația completă cu CDC/saga rămâne NOT RUN.

| Intrare | Rezultat și limită |
|---|---|
| [Eventuate](atf-test-eventuate/README.md) | trei componente MOCK: API, convergență și mesagerie; trei componente SQL embedded: tranzacții, identitate și eșecuri |
| [Setup](atf-setup/README.md) | rețetă Kafka cu digest, readiness și producer/consumer; prerequisites ale hostului separate |
| [Atlas](docs/ATF_Context_Atlas.md) | intrări în cod, invarianti și dovezi, pentru context progresiv |
| [Scop J2](docs/ATF_J2_Scope.md) | catalogul de cinci module, fără UI/Debug sau Playwright |
| [SQL generic](atf-sql/README.md) | JDBC JDK-only, query/binds typed, captură bounded și rezultate imuabile; driver și verdict la consumer |
| [LIVE și infrastructură](docs/ATF_SQL_Live_Verification.md) | observer Kafka și MySQL reale, memorie limitată; proba sintetică nu certifică saga |
| [Feedback](docs/feedback/README.md) | numai restanțele J2 și efectele contractelor comune consumate |

## Diagramă de bază

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Intent["Contract"] -->|observă MOCK| Execution["Execuție"]
    Execution -->|compară integral| Audit["Kit audit"]
    Audit -->|publică| Artifact["Extent / fallback"]
```

<details>
<summary><strong>Legendă — comparație și dovadă</strong></summary>

Contractul și expected-ul aparțin testului. Core și Mock produc observația;
Kit evaluează comparația o singură dată. Reporting publică modelul deja evaluat,
cu preview implicit 240; renderarea nu decide verdictul business.

</details>

## Harta modulelor

POM-ul declară cinci module. J2 exclude Shop/AutoEx, UI și Debug UI;
bibliotecile J0 sunt consumate prin JAR/POM.

| Zonă | Module | Rol în J2 |
|---|---|---|
| platformă activă | atf-sql și atf-validation; Test Kit, Mock și Console prin JAR | contracte runner, transport, validare și diagnostic |
| infrastructură | atf-setup | scripturi Kafka; Maven nu instalează sau pornește servicii |
| aplicație | atf-test-eventuate | suport în main, componente/fixture-uri și adaptor JUnit în test |
| guvernanță | atf-tests | catalog, boundaries, documentație, selecții și identitatea JAR-ului |

### Consum

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Eventuate["Eventuate"]
    Core["Core JAR / Mock"]
    Reporting["Reporting JAR"]
    Setup["Setup"]
    Kafka["Kafka"]
    Eventuate -->|compile| Core
    Eventuate -->|compile| SQL["SQL JDK-only"]
    Eventuate -->|compile| Reporting
    Setup -->|configurează| Kafka
```

<details>
<summary><strong>Legendă — dependențe și infrastructură</strong></summary>

Muchiile compile sunt dependențe Maven. Setup operează infrastructura separat;
nu este un hook de test sau de build. Test Kit și JUnit sunt test-scoped în
consumer. POM-urile sunt autoritatea pentru muchiile complete.

</details>

### Verificare și guvernanță

- [Guvernanța](atf-tests/README.md) verifică deployment-ul real, fără a reduce catalogul când lipsește un modul.
- [Perimetrul fără browser](docs/ATF_J2_Scope.md) este protejat prin catalog explicit și probe negative; sync-ul nu restaurează modulele retrase.
- [Reporting Tests în J0](https://github.com/crististefanita/atf_j0/blob/main_RO/atf-reporting-tests/README.md) păstrează regresiile bibliotecii; J2 verifică propriul adaptor pe JAR.

## Harta straturilor de test

[Strategia de testare](docs/ATF_TestingStrategy.md) explică selecția probelor și perimetrul acceptării. [Ghidul de rulare](docs/ATF_TestingGuide.md) oferă matricea, comenzile și citirea dovezilor. [Rapoartele de testare](docs/testing/reports/README.md) păstrează selecțiile reproductibile și dovezile publicate.

| Nivel | Dovadă curentă sau criteriu |
|---|---|
| unit | primitivele platformei; fără obligativitatea raportului component/E2E |
| component | trei cazuri MOCK și trei SQL embedded, în două suite explicite; SETUP, TEST BODY și TEARDOWN auditabile |
| integration | observer Kafka și citiri SQL reale demonstrate; transportul durabil și aplicația Eventuate au criterii distincte |
| E2E | saga Eventuate, efecte SQL/CQRS și idempotency business; încă nedemonstrate |

Auditarea HTML-ului Extent/fallback în browser nu înseamnă testare UI de produs.
Nu există un journey Shop/AutoEx sau un magazin UI în deployment-ul J2.

## Model de evoluție și verificare

Expected-ul rămâne independent de observație. Promovarea de la MOCK la broker
real cere identitate corelată, witness independent și probe negative; un PASS
pe fixture nu este transferat ca acceptanță Kafka ori saga.

## Secvența executivă API → raport → audit

Dintr-un staging pregătit conform [procesului TMP](docs/ATF_Build_And_Execution_Safety.md):

```powershell
mvn -B -N validate
mvn -B -pl atf-test-eventuate -am -DskipTests install
mvn -B -pl atf-test-eventuate -Dtest=EventuateComponentSuite test
```

[Ghidul Eventuate](docs/ATF_Eventuate_Testing.md) descrie selecțiile și matricea
Extent/fallback. [Setup](atf-setup/README.md) rulează explicit din PowerShell;
o sesiune elevată pregătită în prealabil permite rularea silent.

## Coerență și modificări guvernate

- Build-ul, rapoartele și cache-urile agentului rămân în TMP; sursele se promovează numai după reconcilierea hash-urilor live.
- Reporting se repară în J0; platforma comună se reconciliază selectiv cu J1.
- Scopul J2 fără UI/Debug prevalează asupra unui mirror de surse sau documente din celelalte deployment-uri.

## Aprofundare pe module și contracte

[Arhitectură](docs/ATF_Architecture.md) · [testare](docs/ATF_Testing_Guide.md) ·
[atlas Reporting](docs/ATF_Reporting_Library_Atlas.md) · [verificări executate](docs/ATF_J2_Verification.md).

## Referințe normative

[Index documentație](docs/README.md) · [bune practici de cod](docs/README_Atf_CodeBestPractices.md) ·
[stil documentar](docs/README_Atf_DocumentationBestPractices.md) · [sync workspace](docs/ATF_Workspace_Synchronization.md).

## Core ca bibliotecă — owner și deployment

This consumer has 5 source modules. Core, Reporting, Console, Mock and Test Kit are external libraries, one JAR/POM pair each directly in lib.

[Contractul Core](docs/ATF_Core_Consumer.md) separă sursa, publicarea și acceptanțele J1/J2.
Testele native se păstrează în J0, iar acceptanța pe binar rulează în TMP.

[Acceptanța JSON C2/J9](docs/ATF_JSON_Binary_Verification.md) separă sursa, JAR-ul, rendererele și limitele rămase.

## Core — contract consolidat

[Verificarea Core](docs/ATF_Core_C3_Verification.md) leagă noua pereche JAR/POM de nativele sursă/JAR și de acceptanța fiecărui consumer. Acceptanța C3 a folosit Reporting; livrarea curentă Reporting este consemnată separat mai jos, cu preview 240 și oracole independente.

## Reporting library and audit contracts

[Library provenance](library-provenance.json) records the delivered Core / Reporting pair and each consumer's independent acceptance. J0 owns Reporting source and permanent mock, contract and browser regressions.

| Topic | Current owner contract |
|---|---|
| neutral ACTION/OBSERVE, failures and assertion ownership | [Reporting API](https://github.com/crististefanita/atf_j0/blob/main_RO/atf-reporting/README.md#neutral-ui-attribution-and-failure-ownership) |
| complete PNG, redacted inline evidence and preview 240 | [Inline audit](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/reporting/ATF_Inline_Audit_Contract.md) |
| incremental navigation, cold readiness and original deadlines | [Navigation](docs/ATF_Large_Report_Navigation.md) |
| latest verification note beside the producer package | [Evidence retention](docs/ATF_Workspace_Synchronization.md#release-evidence-retention) |

Library publication/rendering acceptance is separate from new business, device, broker or acoustic ASR execution. Release notes are not stored in project documentation or consumer `lib`.
