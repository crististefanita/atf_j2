# SQL — observații JDBC cu limite explicite

## Pe scurt

SQL este unul dintre cele cinci module locale J2, cu cod principal bazat exclusiv pe JDK 21. Consumatorul răspunde de driver, fabrica de conexiuni, schemă, așteptări și verdict. Reporting și H2 sunt dependențe de test.

| Punct de intrare | Responsabilitate |
|---|---|
| [SqlQuery](src/main/java/atf/sql/query/SqlQuery.java) | Șablon SQL și parametri tipizați, în ordine, fără interpolare |
| [SqlExecutor](src/main/java/atf/sql/execution/SqlExecutor.java) | Conexiune nouă, un singur buget monotonic și o singură execuție |
| [SqlSnapshot](src/main/java/atf/sql/result/SqlSnapshot.java) | Identitate, metadate, rânduri, durată și rezultat imuabile |
| [SqlExecutionFailure](src/main/java/atf/sql/execution/SqlExecutionFailure.java) | Excepția Throwable originală și originea distinctă a eșecurilor de execuție sau publicare |
| [SqlValues](src/main/java/atf/sql/value/SqlValues.java) | Copii defensive ale valorilor și calcul comun al limitei de captură |

## O singură execuție și publicarea faptelor capturate

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["Rezultatul capturii JDBC"]
        direction TB
    Query["Șablon SQL și parametri"] -->|verifică bugetul intrării| JDBC["O singură execuție JDBC"]
    JDBC -->|captură și închidere complete| Complete["Captură COMPLETE"]
    JDBC -->|păstrează un prefix de rând sau celulă| Incomplete["Captură INCOMPLETE"]
    JDBC -->|execuția eșuează| Failed["Captură FAILED"]
    Complete -->|publică o singură dată| Sink["Portul de dovezi al consumatorului"]
    Incomplete -->|publică limita explicită| Sink
    Failed -->|păstrează cauza originală| Sink
    end
```

<details>
<summary><strong>Legendă — rezultatul capturii și verdictul testului</strong></summary>

- Rezultatul capturii înregistrează o observație JDBC. Un eșec așteptat poate satisface cazul, în timp ce captura SQL rămâne FAILED.
- COMPLETE cere rânduri și celule complete, cu închiderea confirmată. INCOMPLETE indică prefixul păstrat dintr-un rând sau dintr-o celulă.
- FAILED păstrează rândurile complete anterioare și cauza originală.
- Dacă doar publicarea eșuează după un SELECT complet, captura rămâne COMPLETE, iar originea eșecului este PUBLICATION. Portul și Reporting folosesc aceeași captură, fără relansarea SQL.

</details>

<details>
<summary><strong>Referințe — implementare și verificare</strong></summary>

- [Executor](src/main/java/atf/sql/execution/SqlExecutor.java)
- [Contractul capturii](src/main/java/atf/sql/result/SqlSnapshot.java)
- [Atașarea eșecului](src/main/java/atf/sql/execution/SqlExecutionFailure.java)
- [Cazuri native](src/test/java/atf/sql/tests/component)

</details>

## Interpretarea capturii

| Limită observată | Acțiunea consumatorului |
|---|---|
| COMPLETE | Folosiți rândurile în ordine și metadatele. Închiderea a fost confirmată. |
| INCOMPLETE | Inspectați prefixul păstrat și limita explicită de captură. requireComplete refuză acest rezultat. |
| FAILED | Inspectați rândurile anterioare complete și cauza originală. Epuizarea bugetului pe coloane sau total după începerea execuției poate produce FAILED. |
| Închidere neconfirmată | Păstrați incertitudinea privind starea resurselor. Anularea pe server cere confirmare distinctă de expirarea clientului. |
| Publicare eșuată după SELECT reușit | Păstrați aceeași captură COMPLETE și clasificați eșecul drept PUBLICATION. |

- Metadatele și rândurile păstrează ordinea, inclusiv etichetele duplicate. SQL NULL, textul null, textul gol și DECIMAL rămân distincte.
- Captura copiază valorile binare și folosește java.time pentru valori temporale. Tipurile neacceptate eșuează explicit.

## Limite și politica de conexiune

| Limită implicită de captură | Valoare |
|---|---:|
| Rânduri | 1,000 |
| Coloane | 128 |
| Text per celulă | 16,384 caractere UTF-16 |
| Binar per celulă | 16,384 octeți |
| Volum total | 4,194,304 unități de calcul conservatoare, inclusiv SQL, parametri, metadate și celule NULL |

- SqlCaptureLimits limitează dovezile păstrate pentru interogarea și rezultatul ATF. Executorul refuză șablonul și parametrii care depășesc limita totală înainte de trimitere.
- Dimensiunea lotului de citire este un indiciu pentru driver. Descrierile Throwable folosesc propria [proiecție cu limite](../docs/feedback/runtime/ATF_SQL_Feedback.md#sql-diagnostic-capture-120).

| Control | Contract |
|---|---|
| Buget de timp | Fabrica primește timpul rămas pentru limitele driverului. Bugetul general acoperă conectarea și citirea, inclusiv timeout-ul JDBC pentru interogări, exprimat în secunde. |
| Expirare și eliberare | La expirare, executorul încearcă anularea sau întreruperea și devine invalid. Închiderea așteaptă cel mult o secundă după firul de lucru și consemnează eliberarea neconfirmată dacă este cazul. |
| Privilegii | Folosiți un cont cu drepturi strict de SELECT. Modul numai în citire este o politică a driverului. |
| Confirmarea driverului | LIVE folosește REQUIRED. Datele de test H2 folosesc REQUESTED, deoarece H2 ignoră indicatorul. |
| Publicare | Parametrii sensibili sunt marcați pentru afișare. Păstrați private valorile brute din captură. |

<a id="native-verification"></a>

## Verificare nativă

Rulați într-un checkout TMP dedicat.

~~~powershell
mvn -B -ntp -pl atf-sql -am "-Dtest=SqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

| Dovadă | Responsabil nativ |
|---|---|
| Rânduri tipizate, etichete duplicate, DECIMAL exact și limite de volum | [Componenta de rezultat](src/test/java/atf/sql/tests/component/SqlResultComponentTest.java) |
| Vizibilitate independentă a efectelor confirmate | [Componenta de tranzacții](src/test/java/atf/sql/tests/component/SqlTransactionComponentTest.java) |
| Timeout, cauză originală și închiderea resurselor | [Componenta de eșec](src/test/java/atf/sql/tests/component/SqlCaptureFailureComponentTest.java) |
| Proiecția Extent sau alternativă și profiluri independente pe metode | [Acceptarea raportului](src/test/java/atf/sql/tests/support/acceptance/SqlReportAcceptance.java) |

Extensia de test transmite faptele capturate prin API-urile publice Reporting. Pașii specifici interogărilor și rezultatelor SQL rămân o [cerere de adoptare în J0](../docs/feedback/libraries/ATF_Reporting_Consumer_Feedback.md). Aserțiunile folosesc previzualizarea de 240 de caractere.
