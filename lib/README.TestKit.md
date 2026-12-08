# Kit de încercare JUnit clasificare și audit

## Pe scurt

Kitul oferă adnotări, comparații evaluate și un ciclu de viață neutru. JAR nu pornește un browser, broker sau ADBși nu publică Extent pe cont propriu.

| Nevoie | API și limită |
|---|---|
| Nivelul testului | `@AtfUnitTest`, `@AtfComponentTest`, `@AtfIntegrationTest`, `@AtfE2eTest`; clasificare numai, fără lansare automată. |
| Comparații auditabile | `RecordedAssertions`; verdictul JUnit precede previzualizarea 240- caracter, care păstrează perechi Unicode complete. |
| Aserțiuni JUnit existente | `AuditedAssertions` în cadrul domeniului de aplicare adaptor; diagnostice leneșe, identitate originală și cauză. Apelurile directe JUnit nu devin auditabile automat. |
| Valori complete | `AssertionValueDisplay` poate primi un observator `Projection` cu rolul preconizat/actual și textul redactat înainte de previzualizare; consumatorul deține reținerea. |
| Faze și curățare | `ComponentAuditExtension` / `ComponentAuditAdapter`, `TestRunInitialization`, `FailureAwareCleanup`. |
| Politici și resurse | Rezolvatoare `Atf*Policy` ; `readResourceUtf8` pentru clasapath/JAR, `requiredPath` pentru un fișier real. |
| Guvernanța în limba sursă | `AtfSourceLanguageScanner` în artefactul Kit de testare selectat; comentarii deterministice Java/MJS , identificatori și siruri de caractere de diagnostic recunoscute cu constatări de cale/linie/construcție; nici inventar de fișiere sau excepții specifice proiectului. |

## Exemplu minim

Adaptorul deține recorderul și publică rezultatul; o nepotrivire păstrează excepția originală JUnit :

```java
import atf.testkit.assertions.RecordedAssertions;

public static void verifyState(RecordedAssertions audit, String actual) {
    audit.equals("State", "ready", actual);
}
```

<a id="scope-and-integration"></a>

## Domeniul de aplicare și integrarea

- Dependență: `atf.api:atf-test-kit` cu `atf.testkit.version` din proiectul POM. Utilizați domeniul de aplicare al testului în modulele de aplicare; compilarea este justificată numai pentru suportul principal-scop într-un modul de încercare. Nu includeți Kit într-o aplicație APK/ QZXZQ.
- JUnit Jupiter API Și Jackson sunt tranzitive. `junit-jupiter-engine` și selecția acesteia; adnotarea la nivel nu înlocuiește `@Test` sau extinderea consumatorului.
- Pentru Extent: adaptorul trimite verificări la `AssertionAuditReport`; `AssertionAuditRun` deține sesiunea comună. Kit nu copiare rander. [Integrarea raportării](README.Reporting.md#scope-and-integration).
- `RecordedAssertions.observe(ComponentAuditObservation)` stochează fapte imuabile în faza actuală, separat de verificarea și acoperirea afirmațiilor. Adaptorul consumatorului decide dacă și cum să le cartografieze la Reporting; Kit nu are nicio dependență de raportare și nu publică niciun rander.
- Injectați dezinfectantul prin `AssertionValueDisplay` înainte de previzualizare. Comparația se execută o dată; valorile stocate sunt delimitate și nu sunt o arhivă completă. Unitățile pure își păstrează propria politică.
- Domeniul de aplicare și resursele sunt per invocare; închideți-le și păstrați cauza inițială. O blocare locală nu izolează politicile globale de cititori externi.
- Scanerul de limbă sursă este utilizat numai prin teste de guvernanță; nu este o dependență de aplicații. Fiecare consumator deține inventarul sursă, excepțiile localizate-date și testul de adoptare.

`AtfTestKitConfigurationLoader` controale `config` pentru utilizare în comun sau dedicat YAMLCăile rămân. YAML-relativ implicit; `testKit.baseDirectory: project` alege părintele `config` pentru rezoluția de sursă/resursa delimitată.

---

Rezultatele Kit de testare împotriva coordonatei Maven, versiune, și JAR/POM hashes. Păstrați controalele comportamentului de adopție și de reținere valoare cu modulul J1 afectat.

## Planul de lansare descoperit

Kit de testare oferă `TestLaunchContext.capture(context)` și imuabil
`TestLaunchSnapshot`. Observatorul `LauncherSessionListener` este descoperit prin
SPI; lansatorul JUnit este o dependență opțională furnizată de către alergător.

- Selectoarele sunt asociate cu configurația planului; o cerere neinterzisă nu este niciodată reutilizată.
- Inventarul și numărul provin de la `TestPlan` filtrat la începutul execuției.
- Sunt incluse testele dezactivate; înregistrările dinamice ulterioare sunt luate în considerare separat.
- Domeniul de aplicare restaura peste lansări cuib și să rămână izolate pe lansări concomitente.
- Un plan dintr-o altă sesiune păstrează inventarul, dar declară proveniența cererii lipsă; fără observator, capturarea este absentă.

Kit nu depinde nici de raportare, nici de UI și nu lansează teste.
publicația instantanee și verifică binarul selectat prin propriul raport.

<a id="shared-library-source"></a>

> **Bibliografie sursă:** [Kit de încercare · ATF J0](https://github.com/crististefanita/atf_j0/blob/main/lib/README.TestKit.md).
> Acest proiect POM, proveniență și teste definesc versiunea consumată și acceptarea locală.
