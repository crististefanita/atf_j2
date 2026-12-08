# Diagnosticare de execuție

## Pe scurt

`atf-console` proiecte ATF evenimente pentru a stdout / stderr: evenimente pe ciclu de viață, durate, și detalii configurabile. Este util pentru monitorizarea unui Maven sau IntelliJ run; artefactul HTML este produs de [Raportare](README.Reporting.md).

## Exemplu minim

Fragment în interiorul unei metode; politica este explicită, iar fluxul rămâne în adaptor:

```java
import atf.console.AtfConsoleReporter;
import atf.console.ConsoleSettings;

var console = AtfConsoleReporter.configuredStdout(
        new ConsoleSettings(true, false));
console.info("Catalogul de scenarii a fost încărcat");
```

`configuredStdout()` citește `atf.report.config` → `ATF_REPORT_CONFIG` → `atf.yaml/yml`; opțiunile sunt:

```yaml
reporting:
  console:
    enabled: true
    detailsEnabled: false
```

## Integrarea și opțiunile

| Intenție | Alegerea |
|---|---|
| Mesaj independent de detalii | `info(...)` |
| Evenimente de tip cu ciclu de viață și durată | `publish(AtfConsoleEvent)` prin portul `AtfConsoleSink` de bază |
| Consola complet dezactivată | `enabled: false` sau `ConsoleSettings.disabled()` |
| Calea de raportare finală în consolă | Constructor cu `reportPathEnabled: true` și evenimentul `REPORT_PUBLISHED` |
| Politica JUnit per clasă | Adaptor JUnit Console și adnotări pentru Kitul de Test; declarați în mod explicit Kitul |

Calea necesită opt-in, o consolă activată și un eveniment cu un artefact confirmat; `detailsEnabled` controlează doar detaliile.

Consola depinde de Core; Kit este opțional pentru integrarea JUnit . Proiecția este diagnostic: compararea și verdictul aparțin testului.

Console refolosiri Descoperirea miezului pentru `atf.yaml/yml`, inclusiv `config/atf.yaml/yml`, în timp ce proprietatea explicită / căile de mediu păstrează prioritate.

---

Înregistrați rezultatele Consola împotriva coordonatei Maven, versiune, și JAR/POM hashes. Păstrați constatările consumatorilor-adapter cu modulul J1 afectat.

<a id="shared-library-source"></a>

> **Bibliografie sursă:** [Consolă · ATF J0](https://github.com/crististefanita/atf_j0/blob/main/lib/README.Console.md).
> Acest proiect POM, proveniență și teste definesc versiunea consumată și acceptarea locală.
