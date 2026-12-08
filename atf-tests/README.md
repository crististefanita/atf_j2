# Teste

## Pe scurt

J2 deține inventarul necesar de cinci module, politicile locale, ambalaje JUnit și dispozitive de fixare negative. Algoritmul de Markdown partajat execută de la fizica Guvernanță Kit JAR. Sursa de producție și regresiile native rămân în J0.

| Poartă | Responsabilitatea nativă |
|---|---|
| [WholeAtfGovernanceSuiteTest](src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java) | Reactor, proprietate, modificări de încercare, lizibilitate, documentare și selecție |
| [J2GovernanceSuite](src/test/java/atf/j2/governance/J2GovernanceSuite.java) | Implementarea, deținerea, selectarea, dispunerea și adoptarea de către consumatori a J2 |
| PlatformLibraryContractTest / PlatformLibraryIntegrityTest | perechi fizice, identitate octet, dispunere plană și mutații respinse |
| [GovernanceLibraryAdoptionTest](src/test/java/atf/libraries/governance/GovernanceLibraryAdoptionTest.java) | Kit de guvernare selectat, POM încorporat și apeluri partajate reale |

<a id="choose-the-gate-by-change"></a>

## Alege poarta prin schimbare

Rulați de la un nou Git de înregistrare checkout în TMP:

~~~powershell
mvn -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

Utilizați cea mai mică poartă afectată în timp ce iterați și poarta completă necesară înainte de livrare. Un inventar necesar lipsă sau o regulă obligatorie trebuie să nu reușească; nu faceți o verificare condiționată de dispariția unui modul.

<a id="test-change-control"></a>

## Găsiți-l pe proprietarul poliței.

| Modificarea care face obiectul reexaminării | Contract și dovadă |
|---|---|
| Un ghid sau o diagramă a proprietarului | [Stilul documentației](../docs/governance/practices/README_Atf_DocumentationBestPractices.md) și [Comenzile diagramei J2](src/test/java/atf/api/tests/governance/documentation/structure/J2DiagramContractTest.java) |
| Surse de încercare protejate | [Registrul de control](../docs/governance/ATF_Test_Changes_Baseline.md) leagă căi exacte, baza Git reală, expirare, motiv și dovada nativă. |
| Pereche sau coordonate de bibliotecă publicate | [Politica de distribuție](src/test/java/atf/api/tests/governance/distribution/README.md) și [Adoptarea Kitului de Guvernare](../docs/governance/ATF_Governance_Library.md) |
| Locații de configurare și proveniență | [Verificarea documentației J2](src/test/java/atf/j2/governance/J2DocumentationGovernanceTest.java) respinge mișcările lipsă, locațiile duplicate vechi și faptele vechi. |

## Revizuirea dovezilor locale

[Pilot LangGraph](src/test/review/README.md) adaugă o cale explicită de verificare a nodului pentru dovezile MOCK capturate. [contract de revizuire](../docs/governance/ATF_Evidence_Review.md) explică ce poate califica pilotul. Utilizați [indicele de feedback](../docs/feedback/README.md) independent pentru criterii deschise.
