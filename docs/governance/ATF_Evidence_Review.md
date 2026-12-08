# Revizuirea dovezilor și integrarea LangGraph

## Pe scurt

Alegeți traseul de revizuire în funcție de întrebarea la care pot răspunde dovezile.

| Întrebare | Sursă de referință |
|---|---|
| Ce garantează implementarea? | [Ghidul modulelor și pachetelor](../README.md), cu legături către sursă |
| Ce s-a întâmplat în testul selectat? | Rezultatul original JUnit/Surefire |
| Respectă un pachet de dovezi MOCK contractul declarat? | [Verificarea locală LangGraph](#local-langgraph-review-boundary) |
| Poate intra raportul LIVE în cohorta publică? | [Calificarea aceleiași execuții](../reporting/ATF_Publication_Gate.md) și inspecția raportului randat |

| Mediu de execuție | Dovezi curente |
|---|---|
| Execuția LangGraph în J2 | LOCAL PILOT |
| Saga aplicației pregătite | [Cohorta calificată](../reporting/ATF_Publication_Gate.md#validated-cohort) |
| Acceptarea aplicației la pornire la rece | [Criteriu deschis](../feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) |

## Sursele de dovezi

~~~mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8}}}%%
flowchart LR
    subgraph Boundary["Surse de dovezi"]
        direction TB
    Context["Surse și ghiduri"] -->|oferă context| Review["Revizuirea de către operator"]
    Native["Rezultatul nativ original"] -->|este comparat cu| Contract["Contractul artefactelor J2"]
    HTML["Raportul original Extent sau alternativ"] -->|este inspectat conform| Contract
    Contract -->|furnizează constatări delimitate| Review
    end
~~~

<details>
<summary><strong>Legendă — context, dovezi și acceptare</strong></summary>

- Fragmentele din sursă și explicațiile generate oferă context. Rezultatul provine din execuția originală, iar așteptarea se stabilește independent.
- JUnit stabilește rezultatul original al invocării. Profilurile J2 verifică faptele și verdictele capturate, iar inspecția vizuală completează aceste verificări.
- Un rezultat FAIL controlat poate fi rezultatul așteptat al unei probe negative. Păstrați invocarea eșuată și rezultatul distinct al acceptării matricei.

</details>

<details>
<summary><strong>Referințe — responsabilități în J2</strong></summary>

- [Strategia canonică](../ATF_TestingStrategy.md)
- [Acceptarea artefactelor Eventuate](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/support/acceptance/EventuateReportAcceptance.java)
- [Acceptarea artefactelor SQL](../../atf-sql/src/test/java/atf/sql/tests/support/acceptance/SqlReportAcceptance.java)
- [Integrarea bibliotecii Reporting](../reporting/ATF_Reporting_Consumer.md)

</details>

<a id="local-langgraph-review-boundary"></a>

## Limita verificării locale LangGraph

Pilotul adaptează modelul de checkpoint din J8 pentru dovezile Eventuate MOCK capturate. LangGraph ordonează regăsirea și verificarea informațiilor. Adaptorul local salvează checkpointul și verifică identitatea intrărilor la reluare.

~~~mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":18,"rankSpacing":16,"padding":7}}}%%
flowchart LR
    Inputs["Sursă"] -->|citează| Cite["Fragmente"]
    Cite -->|salvează| State["Checkpoint"]
    State -->|reia| Verify["Probă nativă"]
    State -->|respinge schimbări| Refuse["Refuz"]
    Verify -->|trimite PASS| Human["Revizuire"]
    Verify -->|refuză| Refuse
~~~

<details>
<summary><strong>Legendă — checkpoint, probă nativă și refuz</strong></summary>

- Traseul principal pornește de la fixarea sursei, trece prin extragerea citărilor și ajunge la checkpointul salvat. Adaptorul local verifică identitatea intrărilor înainte de reluarea probei native.
- Proba nativă compară HTML-ul și XML-ul originale cu un profil independent. Un PASS pentru cazul selectat pune pachetul la dispoziția revizuirii umane.
- Ambele săgeți de refuz încheie revizuirea. Adaptorul refuză o intrare schimbată, iar refuzul nativ vine de la proba dovezilor.

</details>

<details>
<summary><strong>Referințe — persistență și implementare locală</strong></summary>

- [Persistență în LangGraph](https://docs.langchain.com/oss/javascript/langgraph/persistence)
- [Comenzile și calificarea pilotului local](../../atf-tests/src/test/review/README.md)
- [Implementarea grafului și a checkpointului](../../atf-tests/src/test/review/pilot.mjs)
- [Cititorul dovezilor capturate](../../atf-test-eventuate/src/main/java/atf/eventuate/review/README.md)
- [Responsabilitățile bibliotecii și consumatorului](ATF_Governance_Library.md)

</details>

<a id="captured-evidence-adapter-contract"></a>

## Contractul adaptorului de dovezi capturate

| Intrare | Asociere obligatorie |
|---|---|
| Sursă | Identitatea Git, inventarul octeților sursă inclusiv modificările fără commit, politica și interogarea |
| Citări | Fragmente exacte din cele trei documente ale [politicii locale](../../config/review-policy.json), cu cale, interval de linii și hash |
| Selecție | Clasă, metodă, profil, motor de randare și proba intenționată |
| Dovezi | HTML original și XML nativ, cu hash-urile octeților |
| Mediu de execuție | Node, dependențele instalate, pilotul și fișierul de blocare, Java și classpath-ul nativ explicit |
| Checkpoint | Versiunea, citările exacte și nodul în așteptare. O reluare serială finalizată citește rezultatul păstrat. |

<details>
<summary><strong>Limite — refuz, reluare și recuperare</strong></summary>

- Lipsa dovezilor, un inventar obligatoriu gol ori o identitate sau un checkpoint incompatibil determină refuzul. Un conflict de fișiere păstrează eroarea inițială.
- Adaptorul citește un pachet existent. Reluarea exclude relansarea componentei, trimiterea de cereri HTTP și scrierea în SQL sau Kafka.
- Reutilizarea rezultatului acoperă reluarea serială cu aceleași intrări. O reluare concurentă sau o întrerupere în timpul publicării poate repeta verificarea numai în citire.

</details>

## Verificare fără emulator

| Verificare | Ce demonstrează |
|---|---|
| Testele de diagrame și guvernanță J2 | Relațiile declarate, domeniul, starea și politica de lizibilitate a documentației |
| Componentele MOCK/H2 | Contractele deterministe ale aplicației și JDBC |
| Componentele protocolului pilot | Pauza, reluarea, refuzul intrărilor modificate, păstrarea cauzei inițiale și reutilizarea rezultatului serial |
| Calificarea adaptorului nativ | Concordanța identității originale, a rezultatului nativ intenționat și a profilului artefactului |

Rulați pilotul local cu trasarea dezactivată și dependențele fixate într-un mediu extern dedicat. Testele controlate de protocol folosesc doar dependențele pilotului și exclud necesitatea unui LLM, broker, emulator sau serviciu de checkpoint din producție.

[Calificarea nativă](../../atf-tests/src/test/review/README.md#native-qualification) cere descriptorul extern și zero cazuri omise. PASS se aplică pachetului capturat, inclusiv unui FAIL original așteptat într-o probă negativă. Admiterea LIVE se verifică prin propriul contract.
