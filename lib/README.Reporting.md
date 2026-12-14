# Raportarea

## Pe scurt

Raportarea publică datele, comparațiile și verdictul apelantului către Extent/cădere, fără Core sau Kit.

| Nevoie | API |
|---|---|
| Tipul/clasa/cursa de personal/suită | `AssertionAuditRun` |
| Invocare | `run.open(Identity)` → `AssertionAuditReport` |
| Porturi/retragere | `AtfReportPorts` / `HtmlReportSession` |
| HTTP observat | `request.execution(ReportExecutionEvidence)`, cu `ReportResponse` |
| Capturi de ecran | `UiExtentReportSession`; PNG complet |

## Pachetul Reporting adoptat

[JAR-ul](atf-reporting-1.0.0-j34.jar) și [POM-ul](atf-reporting-1.0.0-j34.pom) se distribuie împreună. [Calificarea producătorului](https://github.com/crististefanita/atf_j0/blob/main_RO/release/reporting/1.0.0-j34/README.md) le leagă de sursă și de testele native.

Build-ul proiectului selectează această versiune. Vezi [verificarea consumatorului](../release/reporting-j34/README.md).

## Exemplu minim

Rula individual: `try (var run = open(output)) { publish(run, actual); }`. O suită păstrează run deschis și deschide un scenariu per invocare:

```java
import atf.reporting.audit.AssertionAuditRun;
import atf.reporting.audit.AssertionAuditReport;
import atf.reporting.configuration.ReportingSettings;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.security.SensitiveDataRedactor;
import java.nio.file.Path;
import java.util.List;

public static AssertionAuditRun open(Path output) {
    var settings = ReportingSettings.defaults();
    var redactor = new SensitiveDataRedactor();
    return new AssertionAuditRun(new ExtentReportSession(output, settings, redactor), redactor, settings);
}

public static void publish(AssertionAuditRun run, String actual) {
    boolean passed = "ready".equals(actual);
    var status = passed ? AtfReportStatus.PASS : AtfReportStatus.FAIL;
    var identity = new AssertionAuditReport.Identity("HealthContract", "example", "state is ready", "state", List.of("component"));
    try (var report = run.open(identity)) {
        report.phase("TEST BODY", List.of(new AtfAssertion("State", "ready", String.valueOf(actual), passed)), status, "");
        report.complete(status);
    }
    if (!passed) throw new AssertionError("State differs; inspect the report");
}
```

<a id="scope-and-integration"></a>

## Domeniul de aplicare și integrarea

| Responsabil | Închidere și limită |
|---|---|
| `AssertionAuditRun` | Detine sesiunea; închide publică HTMLfinal. |
| `run.open(identity)` | Împrumută sesiunea; închiderea raportului închide scenariul invocării. |
| Constructor `AssertionAuditReport(session, ...)` | Deține și închide propria sesiune. |

- Utilizați aceleași setări/redactor în run și render; previzualizarea implicită este **240**, citiți prin `assertionMaxDisplayCharacters()`. Valori complete precede previzualizarea.
- Exemplul urmează firul de sesiune; `AssertionAuditRun.extent(...)` serializează publicarea pentru apelanții concomitenti.
- Kit colectează compararea JUnit , evaluată o dată; Raportarea o publică. Apelantul păstrează verdictul, cauza, și calendarul prin `phase(..., timing)`.
- The consumed Reporting API acceptă valori `ReportObservation` opționale prin `phase(..., timing, observations)`. Acestea publică ca fapte INFO în aceeași fază, separate de rândurile de afirmație și verdict; consumatorul deține cartografierea și valorile lor sigure.
- Fails indexează cauza terminală pe rândul ACTION eșuat sau OBSERVE . Vederea testelor păstrează, de asemenea, diagnosticul colapsabil, în timp ce comparațiile independente rămân distincte.
- PNG păstrează viewportul/displayul complet; captura și zoomul aparțin adaptorului. Capturi de ecran identice din același pas păstrează o bucată de probă și prima legendă.
- După aproape, `ReportArtifactInspector.inspect(path, profile)` califică inventarul și resursele integrate; diagnosticele identifică dependențele externe. Traseele text rămân valabile. Inspectorul este static; redarea și interacțiunile sunt verificate separat într-un browser.
- Titlurile sunt publicate ca text literal în Extent și Fallback. Profilul acceptă etichetele originale, inclusiv etichetele multiline. `ReportArtifactProfile.visibleLabel(label)` oferă aceeași proiecție whitespace ca inspectorul.
- Browser-ul aparține apelantului: separați diagnosticul de descoperire JUnit de execuție, închideți contextul înainte de browser, și păstrați cauza originală în timpul curățării.

Durata HTTP vine de la `ReportResponse.duration()`; `detail(...)` păstrează textul apelantului fără a-l transforma într-o măsurătoare de transport.

`AtfReportConfigurationLoader` Descoperi, de asemenea, `config/atf.yaml/yml`. Rezultat sejururi YAML-relativ implicit; `reporting.extent.outputDirectoryBase: project` alege părintele `config` și respinge căi care scapă de acea bază.

---

Artefact consumat: [identitatea și feedback-ul local](README.md#source-and-feedback-ownership).

<a id="shared-library-source"></a>

> **Bibliografie sursă:** [Raportarea · ATF J0](https://github.com/crististefanita/atf_j0/blob/main/lib/README.Reporting.md).
> Acest proiect POM, proveniență și teste definesc versiunea consumată și acceptarea locală.
