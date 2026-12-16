# Eveniment

## Pe scurt

[ghid modul](../../../atf-test-eventuate/README.md) definește observarea Kafka, se limitează HTTP citește, convergență terminală și martorul independent SQL . Laboratorul pregătit are un [cohortă de probe](../../testing/ATF_Evidence_Catalog.md)calificat. Pregătirea la rece încă mai are un criteriu de acceptare separat.

<a id="evt-local-01"></a>

## EVT-LOCAL-01

**Priority: 90/100. Proprietar: J2 disponibilitatea aplicației.** Laboratorul pregătit a trecut [cohortă de publicare](../../reporting/ATF_Publication_Gate.md#validated-cohort). Răspunsul inițial de afaceri latență rămâne deschisă.

| Observare reală | Rezultat |
|---|---|
| Sănătate și lider CDC | Gata în laboratorul redus |
| Primul client POST | Clientul a expirat la două secunde, serverul a fost finalizat după aproximativ 5.4 secunde |
| Curățarea clienților | Clientul exact târziu verificat absent după reconciliere, cu zero POSTs |
| Primul ordin POST | Opt verificări au trecut, un ordin POST expirat, independent SQL observat ulterior APPROVED și o rezervare |
| Concilierea ordinii | Client exact, comanda și rezervare eliminate. Rapoarte de citire independente zero; original FAIL reținut |
| Laborator pregătit | Selecțiile native 8/8 au trecut de aceeași calificare, inclusiv de curățare verificată per caz admis |
| Criteriul final închis de sănătate | Suitele de randatoare 2/2 s-au dovedit a fi zero pentru POSTs pentru toate cele trei cazuri |
| Eșec după martor | 2/2 suite de randere conservate nativ FAIL și verificat curățare comis |

- Măsurați inițializarea primei cereri pentru atât serviciile de aplicare. Verificați sarcinile de consum Kafka și refuzul atunci când un subiect necesar este absent.
- Folosiți calificarea numai pentru citire și termenele limită existente. Păstrați dovada de pornire la rece separată de cohorta de laborator pregătită.

**Rămâne închidere:** demonstra o aplicație curată la rece-start rula în termenele existente. Observați atât răspunsurile inițiale de afaceri și sarcinile de consum aplicație după disponibilitatea numai-citire. Menține cohorta pregătită ca dovadă istorică calificată.

<a id="evt-idempotency-02"></a>

## EVT-IDEMPOTENCY-02

** Prioritate: 88/100Proprietar: Acceptarea cererii J2; depinde de EVT-LOCAL-01.** Duplică livrarea cu același mesaj ID, o nouă activitate de afaceri și o repetare POST.

- Demonstrează două livrări și un efect SQL , rezervare de credit coerentă și proiecția CQRS în amonte.
- Include creditul concomitent și recuperarea CDC cu martori independenți; calificați varianta exactă în amonte înainte de a raporta un defect în amonte.
- Menține regresiile H2 evitând în același timp aserțiunile că o constrângere UNIQUE de fixare dovedește deduplicarea în amonte.

**Closure:** efectele reale nominale, duplicate și eșuate au rapoarte corelate și oracole independente. Nu există reluări mutații sau așteptări relaxate.

<a id="evt-convergence-contract-86"></a>

## EVT-CONVERGENCE-CONTRACT-86

**Prioritate 84/100 · responsabil adaptorul HTTP LIVE J2.** [Pachetul de convergență](../../../atf-test-eventuate/src/main/java/atf/eventuate/await/README.md) consemnează citirile în timp limitat și starea finală, cu dovezi controlate pentru propagarea termenului și păstrarea cauzei. Anularea pe o rețea reală rămâne de verificat.

**Dovada obtinuta**

- Exercițiu lent sau blocat HTTP individual și printr-un apartament. Asigură termenul limită existent, rezultatul anulării, istoricul terminal și cauza originală.
- Verificați dacă un răspuns absent rămâne absent și un rezultat nesigur server rămâne explicit după anulare. Verificați reluarea zero a unui POSTexpediat .

<a id="evt-console-path-79"></a>

## EVT-CONSOLE-PATH-79

**Prioritate: 79/100. Proprietar: J2 JUnit Adaptor.** [ghidul proprietarului raportului](../../../atf-test-eventuate/src/main/java/atf/eventuate/reporting/README.md#console-path) documentează punctul de emisie curent. Adaptorul verifică politica de adnotare a clasei și printează imediat după închidere, fără verificarea globală a efectului Consolei la acel moment.

Publicare de rute prin intermediul politicii Console existente, păstrând în același timp explicit AtfReportPath opt-in. Evitați un alt formatter, comutator sau modul. Dovediți activat/dezactivat, opt-in on/off, domeniu de aplicare individual/suită, spații în căi și eșecul publicării.

- **Closure:**
- dezactivat nu emite nimic; activat emite o cale absolută numai după publicarea cu succes.
- Calificarea primitivă a Console nu închide bypass-ul apelantului.

<a id="evt-kafka-capture-121"></a>

## EVT-KAFKA-CAPTURE-121

- **Priority: 84/100. Proprietar: J2 Kafka capture.**
- Un apel de decodor controlat a păstrat o cheie 1,048,576- caracter cu un plic 106- caracter.
- Niciun broker nu a fost contactat.
- Setările 65,536- verificarea valorii caracterelor și Kafka aduce nu leagă fiecare câmp reținut sau nu agregat ATF dovezi.

Definește unități explicite și limite pentru chei, câmpuri de plic și reținere agregată. Refuză un eveniment supra-bugetar înainte de a-l păstra, menținând prefixul acceptat, coordonatele brokerului și rațiunea omisiune/eșec. Dovedește limitele, multe evenimente individuale valabile, text multi-byte și publicație eșuată cu excepția primară inițială.

- **Closure:**
- contractele pure și acceptarea de obiecte de consum stabilesc dovezi delimitate, incomplete și adevărate.
- Nu etichetați niciodată un prefix trunchiat COMPLETE sau aruncați în tăcere înregistrările străine.
- Tamponarea clienților și reținerea ATF rămân bugete separate.

<details>
<summary><strong>Control tehnic pentru oracolul raportului terminal</strong></summary>

```yaml
testChanges:
  - id: J2-TERMINAL-FALLBACK-ORACLE-EN
    status: ACTIVE
    base: 4f24bd58f8211f86732218b9a80b1c87d19cf01c
    expires: 2027-01-05
    reason: Leagă verdictele aserțiunilor de rezumatul vizibil după schimbarea formatului bibliotecii.
    proof: mvn -B -ntp -pl atf-test-eventuate -am -Dtest=EventuateTerminalEvidenceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/support/acceptance/TerminalArtifactAudit.java
  - id: J2-TERMINAL-FALLBACK-ORACLE-RO
    status: ACTIVE
    base: f77443e2c47978268e7c29989b311df85f64e27d
    expires: 2027-01-05
    reason: Leagă verdictele aserțiunilor de rezumatul vizibil după schimbarea formatului bibliotecii.
    proof: mvn -B -ntp -pl atf-test-eventuate -am -Dtest=EventuateTerminalEvidenceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/support/acceptance/TerminalArtifactAudit.java
```

</details>

<details>
<summary><strong>Revizie activă · adoptarea Governance Kit</strong></summary>

```yaml
testChanges:
  - id: J2-GOVERNANCE-G20-EN
    status: ACTIVE
    base: d5df61c6228ab815ff43d7c38b9ab5cd340bca6c
    expires: 2026-12-30
    reason: Leagă perechea Governance Kit calificată și fixează inventarul surselor de test Reporting independente.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryIntegrityTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-tests/src/test/java/atf/j2/governance/J2DeploymentGovernanceTest.java
      - pom.xml
  - id: J2-GOVERNANCE-G20-RO
    status: ACTIVE
    base: 149dbfdacaf3afc5c1745e7791c2aca1e87a1c44
    expires: 2026-12-30
    reason: Leagă perechea Governance Kit calificată și fixează inventarul surselor de test Reporting independente.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryIntegrityTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-tests/src/test/java/atf/j2/governance/J2DeploymentGovernanceTest.java
      - pom.xml
```

</details>
