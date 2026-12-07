# Ghid de testare J2

## Pe scurt

Alege nivelul după [strategia de testare](ATF_TestingStrategy.md). Matricea leagă fiecare selecție de comanda sau procedura ei și de dovada pe care o produce.

<a id="test-matrix"></a>

## Matricea testelor

| Perimetru | Nivel | Selecție | Dovezi |
| --- | --- | --- | --- |
| `atf-sql` | Unitar și componentă | Contract, erori și `SqlComponentSuite` | Rezultat JUnit și comparații H2/JDBC |
| `atf-test-eventuate` | Componentă | `EventuateComponentSuite` și `EventuateSqlComponentSuite` | Rezultat JUnit, cazuri MOCK și observații SQL |
| `atf-setup` | Componentă și E2E de infrastructură | [Contracte și provisioning](testing/reports/README.md#provisioning-podman) | Recepția setup-ului din mediul ales |
| Eventuate | Integrare | [Observarea brokerului și a SQL](ATF_Testing_Guide.md) | Dovezi corelate ale infrastructurii folosite |
| Eventuate | E2E de aplicație | [`EventuateLiveE2eSuite`](testing/reports/README.md#suita-e2e) | Răspuns HTTP, mesaj corelat și efecte persistente |
| `atf-tests` | Guvernanță | `WholeAtfGovernanceSuiteTest` | Regula, locația și rezultatul nativ |

## Rularea verificărilor

Rulează din rădăcina reactorului. Aceste selecții de componentă folosesc colaboratori controlați și H2.

```powershell
mvn -B -ntp -pl atf-sql -am "-Dtest=SqlQueryContractTest,SqlExecutorFailureTest,SqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateComponentSuite,EventuateSqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Folosește [inventarul tehnic](ATF_Testing_Guide.md) pentru guvernanță, opțiunile de setup și observatorii live. Pentru E2E, pregătește aplicația HTTP, Kafka, CDC și SQL, apoi urmează [comanda și precondițiile suitei](testing/reports/README.md#suita-e2e).

## Citirea dovezilor

Pornește de la rezultatul JUnit și identificatorul selecției. [Indexul rapoartelor](testing/reports/README.md) arată cum generezi și citești Extent pentru componente și E2E. Un provisioning reușit demonstrează setup-ul. Pentru acceptarea sagăi trebuie verificate efectele de business prin suita E2E. Marchează `NOT RUN` când lipsesc precondițiile și înregistrează ce lipsește.
