# Validare — contractele răspunsurilor și decizii

## Pe scurt

Modulul stabilește o decizie din faptele răspunsului Core și contractul definit de apelant. Un port neutru de publicare primește rândurile evaluate și verdictul.

| Limită | Punct de intrare |
|---|---|
| Reguli pentru răspuns și căutarea resurselor de schemă | [Contract](src/main/java/atf/validation/contract) |
| Evaluare unică și politică strictă sau de avertizare | [Evaluare](src/main/java/atf/validation/evaluation) |
| Publicare independentă de motorul de randare | [ResponseContractReporter](src/main/java/atf/validation/publishing/ResponseContractReporter.java) |
| Evaluarea câmpurilor AI capturate | [AiEvaluationEvaluator](src/main/java/atf/validation/ai/AiEvaluationEvaluator.java) |
| Integrare în consumator și exemple | [Ghidul de testare API](../docs/testing/ATF_Api_Test_Guide.md) |

## De la răspuns la decizie

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    subgraph Boundary["Evaluare, decizie și publicare"]
        direction TB
        Response["Răspuns Core"] -->|furnizează fapte| Rules["Evaluarea regulilor"]
        Contract["Contractul cazului"] -->|declară așteptările| Rules
        Rules -->|furnizează rânduri evaluate| Policy["Politica de rezultat"]
        Policy -->|prin adaptorul de raportare| Port["Portul de validare"]
    end
```

<details>
<summary><strong>Legendă — fapte, așteptări și publicare</strong></summary>

- Cazul și răspunsul furnizează intrări independente. Fiecare regulă compară valorile complete prin contractul său înainte de afișare.
- Politica derivă verdictul din rândurile evaluate. Portul afișează aceleași rânduri pe baza evaluării deja efectuate.
- La înregistrarea rândurilor, modulul limitează și maschează valorile afișate. Rezultatul comparației reflectă intrarea completă.

</details>

<details>
<summary><strong>Referințe — implementare și controale</strong></summary>

- [Evaluator](src/main/java/atf/validation/evaluation/ValidationEvaluator.java)
- [Politica implicită](src/main/java/atf/validation/evaluation/DefaultValidationOutcomePolicy.java)
- [Verificările portului de înregistrare](src/test/java/atf/validation/ResponseContractReporterTest.java)

</details>

## Fidelitatea JSON și a schemelor

| Limită la intrare | Interpretare | Dovadă nativă |
|---|---|---|
| Prezența corpului și a căii | Distinge documentele invalide sau absente, căile lipsă și valorile JSON null explicite. | [Teste de prezență](src/test/java/atf/validation/JsonPresenceContractTest.java) |
| Textul scalar și egalitatea în schemă | Regulile scalare compară textul complet și refuză containerele. Regulile enum/const ale schemei compară valorile JSON cu tip. | [Teste pentru scalari](src/test/java/atf/validation/scalar/JsonScalarEqualityContractTest.java) și [egalitate în schemă](src/main/java/atf/validation/contract/schema/JsonValueEquality.java) |
| Tipul media JSON | Analizează tipul, inclusiv sufixele structurate acceptate și diferențele de majuscule. Tipul media provine din tipul declarat, independent de parametri. | [Teste pentru tipul media](src/test/java/atf/validation/media/JsonMediaTypeContractTest.java) |
| Schemă | Refuză funcționalitățile neacceptate, resursele invalide și referințele care nu se pot rezolva. | [Teste de schemă](src/test/java/atf/validation/JsonSchemaContractTest.java) |

[Funcționalitățile schemei](src/main/java/atf/validation/contract/schema/JsonSchemaCapabilities.java) și [egalitatea valorilor cu tip](src/main/java/atf/validation/contract/schema/JsonValueEquality.java) definesc subsetul implementat.

## Decizie și audit

| Selecție | Comparații eșuate |
|---|---|
| Strictă, implicită în J2 | FAIL. Când apelantul solicită oprire la primul eșec, publicatorul transmite decizia înainte de a arunca excepția. |
| Avertizare explicită | WARNING. Comparațiile eșuate rămân vizibile. |
| Politica de aserțiuni a JUnit | Apelantul poate primi decizia publicată cu throwOnFailure dezactivat și o poate verifica independent. |

- ResponseContract refuză seturile goale de reguli și evaluarea repetată.
- O excepție de evaluare rămâne cauza principală chiar dacă eșuează și publicarea diagnosticului ori închiderea resursei.
- Aserțiunile folosesc previzualizarea de 240 de caractere din J2. Previzualizarea corpului are o limită proprie.

[Integrarea Reporting](../docs/reporting/ATF_Reporting_Consumer.md) definește limita adaptorului.

## Evaluarea câmpurilor AI capturate

[AiEvaluationEvaluator](src/main/java/atf/validation/ai/AiEvaluationEvaluator.java) primește așteptările pentru câmpuri definite de caz, câmpurile observate și metadatele invocării și ale sursei. El returnează comparații pe câmpuri, un scor ponderat și eșecuri decisive, inclusiv lipsa fundamentării obligatorii în surse. Invocarea și regăsirea informațiilor aparțin apelantului.

[Testele evaluatorului pur](src/test/java/atf/validation/ai/AiEvaluationEvaluatorTest.java) verifică politicile câmpurilor și admiterea referințelor la sursă. [Pilotul LangGraph](../atf-tests/src/test/review/README.md) are propriul protocol pentru dovezile Eventuate capturate.

## Verificare

Rulați în TMP testele unitare selectate pentru Validation. [Componenta API Eventuate](../atf-test-eventuate/src/test/java/atf/eventuate/tests/component/EventuateApiContractComponentTest.java) și [verificările artefactului](../atf-test-eventuate/src/test/java/atf/eventuate/tests/support/acceptance/ValidationReportAcceptance.java) confirmă acceptarea raportului randat în consumator.

[Feedbackul pentru validare](../docs/feedback/libraries/ATF_Validation_Feedback.md) primește contraexemple noi privind contractul public. Remedierile demonstrate se consemnează în contract.
