# Registrul schimbărilor de teste J2

<a id="controalele-privind-schimbarea-de-încercare"></a>

## Pe scurt

Testele și controalele locale aparțin proiectului J2. J0 întreține regulile și bibliotecile comune.

<a id="test-change-review"></a>

## Revizuirea unei schimbări

J2 protejează POM-urile și sursele de test din domeniul politicii locale. Responsabilul declară baza Git, căile exacte, motivul, termenul și selecția Maven.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Revizuirea unei schimbări de test
    accDescr: Baza și calea aleg controlul. Proba nativă susține intrarea din registru.
    Scope["Diferență revizuită"] -->|alege| Control["Control local"]
    Control -->|indică| Proof["Probă JUnit"]
    Proof -->|susține| Record["Registru"]
```

<details>
<summary><strong>Legendă — domeniu, probă și registru</strong></summary>

- Politica J2 stabilește căile protejate. Mutarea se tratează ca ștergere și adăugare. Pentru ștergere, controlul declară `allowDelete`.
- Testul JUnit verifică dacă fiecare cale modificată are un singur control eligibil pentru baza și termenul declarate.
- Păstrează XML-ul Surefire al probei relevante. Mută controlul verificat din feedback în registru.

</details>

<details>
<summary><strong>Referințe — domeniu și verificare</strong></summary>

- [Domeniul căilor protejate](../../atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java)
- [Proba nativă](../../atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangeGovernanceTest.java)
- [Feedbackul responsabilului](../feedback/README.md)
- [Registrul bibliotecii J0](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Test_Changes_Baseline.md)

</details>

<details>
<summary><strong>Rulează verificarea nativă</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests -am "-Dtest=TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=$base" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

## Controale curente

<details>
<summary>Control verificat — Documentația J2, diagramele și revizuirea dovezilor locale</summary>

```yaml
testChanges:
  - id: J2-DOCUMENTATION-GOVERNANCE-20261207
    status: VERIFIED
    base: e3d86772ed20838a3ac42eba15fc29df822897cf
    expires: 2027-01-06
    reason: Alinierea implementării binare și documentarea, apoi consolidarea diagramelor bazate pe sursă, legende și politica nativă fără emulator fără schimbarea numărului de module.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest -Dsurefire.failIfNoSpecifiedTests=false test
    allowDelete: true
    paths:
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/support/review/NativeReviewCommand.java
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureOwnershipBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/FeedbackTestChangeRequests.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicyTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/BinaryReportingFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/DeploymentFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeploymentTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurfaceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/BinaryCoreFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/CoreGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/CoreGovernanceSurfaceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationDiagramGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationGovernanceSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationProseGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationStyleGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DynamicPathDocumentationArchitectureTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContracts.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguageGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguagePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguageRules.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/legend/DiagramLegendRules.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/DocumentationLocalLinks.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/MarkdownAnchorIndex.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/J2DiagramContractTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/J2TestingStrategyGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-tests/src/test/java/atf/j2/governance/J2DeploymentGovernanceTest.java
      - atf-tests/src/test/java/atf/j2/governance/J2DocumentationGovernanceTest.java
      - atf-tests/src/test/java/atf/j2/governance/J2GovernanceSuite.java
      - atf-tests/src/test/java/atf/j2/governance/J2Project.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - atf-tests/src/test/java/atf/libraries/governance/GovernanceLibraryAdoptionTest.java
      - atf-tests/src/test/review/README.md
      - atf-tests/src/test/review/native-review.mjs
      - atf-tests/src/test/review/package-lock.json
      - atf-tests/src/test/review/package.json
      - atf-tests/src/test/review/pilot.mjs
      - atf-tests/src/test/review/pilot.test.mjs
      - atf-tests/src/test/review/review-inputs.mjs
      - atf-tests/src/test/review/source-context.mjs
      - pom.xml
```

</details>

<details>
<summary>Control verificat — disponibilitatea, curățarea și publicarea probelor</summary>

```yaml
testChanges:
  - id: J2-EVENTUATE-PUBLICATION-20261207
    status: VERIFIED
    base: e3d86772ed20838a3ac42eba15fc29df822897cf
    expires: 2027-01-06
    reason: Prevenirea mutațiilor de afaceri înainte de pregătire, calificare de curățare deținute și corelarea rezultatelor native originale cu rapoarte auditate independent artefacte.
    proof: mvn -B -ntp -pl atf-test-eventuate,atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest,LiveReadinessContractTest,OwnedCleanupContractTest,MysqlAccessContractTest,KafkaCorrelationContractTest,PublicationGateContractTest -Dsurefire.failIfNoSpecifiedTests=false test
    allowDelete: false
    paths:
      - atf-test-eventuate/pom.xml
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/e2e/EventuateApprovedOrderE2eTest.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/e2e/EventuateInsufficientCreditE2eTest.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/e2e/EventuateUnknownCustomerE2eTest.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/e2e/support/LiveExecutions.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/e2e/support/LiveOrderChecks.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/support/EventuateComponentExtension.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/support/publication/EventuatePublicationCommand.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/support/publication/LiveExpectedProfiles.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/live/cleanup/MysqlAccessContractTest.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/live/cleanup/OwnedCleanupContractTest.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/live/kafka/KafkaCorrelationContractTest.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/live/readiness/LiveReadinessContractTest.java
      - atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/publication/PublicationGateContractTest.java
```

</details>

## Controale istorice

[Original istoric YAML](../../config/provenance/test-change-controls.yaml) păstrează IDsoriginal, baze, motive și de expirare fără a le rebasing la această desfășurare. Înregistrările istorice neeligibile nu sunt autorizație curentă. Actuala identitate a arhivei [manifest](../../lib/library-provenance.json) înregistrează.

[Politica nativă](../../atf-tests/README.md#test-change-control) · [Regulile spațiului de lucru](../execution/ATF_Workspace_Rules.md)

## J2-PACKAGE-COHESION-20261209

```yaml
testChanges:
  - id: J2-PACKAGE-COHESION-20261209-EN
    status: VERIFIED
    base: aaeb57e00e253c7baebe6b8bc1fdbe4ea40c4620
    expires: '2027-03-09'
    reason: Reuse the published J0 cohesion rule and cover all authored Maven source roots in J2.
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=J2OwnershipGovernanceTest,TestChangeGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/j2/governance/J2OwnershipGovernanceTest.java
  - id: J2-PACKAGE-COHESION-20261209-RO
    status: VERIFIED
    base: f4d4417424b98842e1dbdb837a0dd5bf9bb2cd34
    expires: '2027-03-09'
    reason: Reuse the published J0 cohesion rule and cover all authored Maven source roots in J2.
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=J2OwnershipGovernanceTest,TestChangeGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/j2/governance/J2OwnershipGovernanceTest.java
```

## J2-DOC-GROUPS-20261209

```yaml
testChanges:
  - id: J2-DOC-GROUPS-20261209-EN
    status: VERIFIED
    base: 969fce7b70ae5a381e8bd0bfc2e8185c7597baf6
    expires: '2027-03-09'
    reason: Aplică regula J0 în selecția documentară existentă. Verifică a noua intrare de tip ghid sau subgrup, indexul lipsă și excluderea artefactelor.
    proof: 'mvn -B -ntp -pl atf-tests -am "-Dtest=J2DocumentationGovernanceTest#thematicNavigationKeepsIndexedGroupsOfAtMostEightEntries+oversizedAndUnindexedGroupsHaveIndependentRepairs,TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=969fce7b70ae5a381e8bd0bfc2e8185c7597baf6" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-tests/src/test/java/atf/j2/governance/J2DocumentationGovernanceTest.java
  - id: J2-DOC-GROUPS-20261209-RO
    status: VERIFIED
    base: e878b572492e832b4d1b8b21bf4247d39ec49541
    expires: '2027-03-09'
    reason: Aplică regula J0 în selecția documentară existentă. Verifică a noua intrare de tip ghid sau subgrup, indexul lipsă și excluderea artefactelor.
    proof: 'mvn -B -ntp -pl atf-tests -am "-Dtest=J2DocumentationGovernanceTest#thematicNavigationKeepsIndexedGroupsOfAtMostEightEntries+oversizedAndUnindexedGroupsHaveIndependentRepairs,TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=e878b572492e832b4d1b8b21bf4247d39ec49541" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-tests/src/test/java/atf/j2/governance/J2DocumentationGovernanceTest.java
```
