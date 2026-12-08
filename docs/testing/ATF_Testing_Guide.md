# J2 — ghid de testare

## Pe scurt

[Strategia de testare](../ATF_TestingStrategy.md) definește nivelurile și dovezile necesare. Acest ghid descrie selecțiile care pot fi executate.

Selectați explicit testele native și păstrați evidența cazurilor executate. Testele unitare, testele de componentă, guvernanța și testele LIVE E2E într-un laborator pregătit demonstrează lucruri diferite.

| Nivel | Verificare nativă | Limită |
|---|---|---|
| Unitar | Contracte SQL pentru valori și eșecuri, plus teste de politică Eventuate | Fără obligația de a publica un raport |
| Componentă | [Suita SQL](../../atf-sql/src/test/java/atf/sql/tests/suites/SqlComponentSuite.java), [suita MOCK](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateComponentSuite.java) | Datele de test verifică doar contractul ATF selectat. |
| Verificarea aplicației cu date încorporate | [Suita SQL Eventuate](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateSqlComponentSuite.java) | H2 folosește o schemă separată de cea a aplicației instalate. |
| Guvernanță | [Suita completă](../../atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java) | Politica locală și mecanismele bibliotecilor comune efectiv încărcate |
| LIVE E2E | [Suita activată explicit](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateLiveE2eSuite.java) | Necesită laboratorul real și se califică separat. |

## Comenzi

Rulați de la rădăcina unui checkout dedicat în TMP. Folosiți un depozit Maven privat când lucrează în paralel un alt consumator.

```powershell
mvn -B -ntp -pl atf-sql -am "-Dtest=SqlQueryContractTest,SqlExecutorFailureTest,SqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateComponentSuite,EventuateSqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

## Acceptarea rapoartelor

Păstrați separat rezultatele native și inspecția rapoartelor. Componentele care produc rapoarte folosesc aserțiuni standard cu detalii pliabile. Erorile controlate păstrează atât rezultatul intenționat al testului, cât și cauza originală capturată.

Punctele de intrare pentru acceptarea SQL și Eventuate păstrează fișele originale ale fiecărei selecții. Rulați separat matricea de acceptare pentru a obține această dovadă. Compilarea clasei de suport verifică doar compilarea.

## Admiterea LIVE

Consultați [configurarea](../../atf-setup/README_Eventuate.md). Înainte de prima modificare a datelor, confirmați disponibilitatea observatorilor, serviciilor și CDC, precum și memoria disponibilă. Remediați precondițiile eșuate înainte de trimitere, în limitele de timp existente și fără a retrimite un POST.
