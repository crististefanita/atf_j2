# J2 — ghid de testare

## Pe scurt

Folosește [strategia de testare](../ATF_TestingStrategy.md) pentru a alege nivelul și [matricea](#j2-test-matrix) pentru a găsi selecția nativă, comanda și dovada.

<a id="j2-test-matrix"></a>

## Matrice de testare

| Nivel | Selecție nativă | Comandă și condiții | Dovadă și limită |
| --- | --- | --- | --- |
| Unitar | [Contract SQL](../../atf-sql/src/test/java/atf/sql/tests/unit/SqlQueryContractTest.java), [eșec SQL](../../atf-sql/src/test/java/atf/sql/tests/unit/SqlExecutorFailureTest.java), [comandă Eventuate](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/EventuateOrderContractTest.java), [convergență](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/EventuateConvergenceEvidenceTest.java) și [dovadă terminală](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/EventuateTerminalEvidenceTest.java) | [Comenzi unitare locale](#j2-unit-selections) | XML Surefire și diagnostic original pentru reguli izolate. |
| Componentă SQL | [SqlComponentSuite](../../atf-sql/src/test/java/atf/sql/tests/suites/SqlComponentSuite.java) | [Comenzi locale pentru componente](#j2-component-selections), cu H2 încorporat și intrări JDBC controlate | XML-ul Surefire și raportul suitei acoperă rezultatele tipizate, vizibilitatea tranzacțiilor și eșecurile. [Contractul raportului SQL](../../atf-sql/README.md#native-verification) |
| Componentă Eventuate MOCK | [EventuateComponentSuite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateComponentSuite.java) | [Comenzi locale pentru componente](#j2-component-selections), cu date API și mesaje de test finite | XML-ul Surefire și raportul suitei acoperă rutele simulate, convergența și ordinea mesajelor din fixture. [Rapoarte istorice de componentă](reports/README.md) |
| Componentă Eventuate H2 | [EventuateSqlComponentSuite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateSqlComponentSuite.java) | [Comenzi locale pentru componente](#j2-component-selections), cu schema de test încorporată | XML-ul Surefire și raportul suitei acoperă citirile JDBC independente, vizibilitatea tranzacțiilor, identitatea și eșecurile în H2. [Rapoarte istorice de componentă](reports/README.md) |
| Guvernanță | [WholeAtfGovernanceSuiteTest](../../atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java) și verificările de [contract](../../atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java) și [integritate](../../atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java) ale bibliotecilor | [Comandă locală de guvernanță](#j2-governance-selection), cu Node.js și versiunile de biblioteci fixate de reactor | XML Surefire și diagnostic original pentru politica proiectului, contractele bibliotecilor și proveniență. |
| Integrare de infrastructură | [Run-EventuateAcceptance](../../atf-setup/Run-EventuateAcceptance.ps1) | [Rețeta probei de infrastructură](../../atf-setup/README_Eventuate.md), cu Kafka și MySQL reale și resurse deținute explicit | Raportul și fișa originală a probei acoperă un eveniment sintetic. [Dovezi istorice de infrastructură](reports/README.md) |
| LIVE E2E pregătit | [EventuateLiveE2eSuite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateLiveE2eSuite.java) | [Admitere și comandă LIVE](#j2-live-selection), după verificarea disponibilității, schemei și memoriei | XML-ul Surefire original, raportul și datele rulării leagă HTTP-ul aplicației de observația terminală Kafka și citirea SQL independentă. [Catalogul de dovezi](ATF_Evidence_Catalog.md) · [Lotul calificat în laboratorul pregătit](../reporting/ATF_Publication_Gate.md#validated-cohort) |

## Comenzi

Rulează de la rădăcina unui checkout dedicat în TMP, cu JDK 21 și Maven. Folosește un depozit Maven privat când lucrează în paralel un alt consumator. Comenzile unitare, de componentă și de guvernanță selectează verificări locale.

<a id="j2-unit-selections"></a>

### Teste unitare

~~~powershell
mvn -B -ntp -pl atf-sql -am "-Dtest=SqlQueryContractTest,SqlExecutorFailureTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateOrderContractTest,EventuateConvergenceEvidenceTest,EventuateTerminalEvidenceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

<a id="j2-component-selections"></a>

### Suite de componentă

~~~powershell
mvn -B -ntp -pl atf-sql -am "-Dtest=SqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateSqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

<a id="j2-governance-selection"></a>

### Guvernanța reactorului

~~~powershell
mvn -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

## Acceptarea rapoartelor

Citește mai întâi `target/surefire-reports` din modulul selectat. Corelează cazul și verdictul cu raportul HTML atunci când selecția produce unul. Deschide aserțiunile de componentă și inspectează comparațiile evaluate și cauza originală când datele de test provoacă un eșec.

Rulează selecția existentă de acceptare a artefactului [SQL](../../atf-sql/README.md#native-verification) sau [Eventuate](ATF_Eventuate_Testing.md) când verifici contractul raportului. Păstrează fișa originală a fiecărei rulări.

<a id="j2-live-selection"></a>

## Admiterea LIVE

Urmează [rețeta laboratorului](../../atf-setup/README_Eventuate.md) pentru a pregăti un runtime sigilat, a confirma disponibilitatea observatorilor, serviciilor și CDC și a verifica schema, permisiunile de curățare și memoria înainte de trimitere. Setează `$runtimeDirectory` la acel runtime și `$runDirectory` la un director nou pentru rezultate.

~~~powershell
./atf-setup/Run-RemoteEventuateSelection.ps1 -RuntimeDirectory $runtimeDirectory -Selection live-suite -Renderer EXTENT -OutputDirectory $runDirectory
~~~

Verifică rularea originală cu [poarta de publicare](../reporting/ATF_Publication_Gate.md), folosind aceeași selecție și același renderer. Acceptarea completă a aplicației include în continuare criteriul pornirii la rece. [Criterii de acceptare a aplicației](../feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01)
