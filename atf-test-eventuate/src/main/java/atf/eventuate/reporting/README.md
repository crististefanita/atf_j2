# Proiecție de raport de eveniment

## Pe scurt

Acest pachet de proiecte captate dovezi de invocare în render-ul de raportare selectate. Adaptorul JUnit furnizează rezultate de fază și comparații Test Kit. J0 furnizează randorul prin binarul publicat.

| Investigarea | Citiți mai întâi | Dovada de pornire |
|---|---|---|
| Raportează proprietatea, închiderea sau calea | [ComponentReportRun](ComponentReportRun.java) și [Adaptor JUnit](../../../../../test/java/atf/eventuate/tests/support/EventuateComponentExtension.java) | [Acceptarea raportului de eveniment](../../../../../test/java/atf/eventuate/tests/support/acceptance/EventuateReportAcceptance.java) |
| Răspunsul sau istoricul convergenței HTTP lipsă | [Editor API](ApiEvidencePublisher.java) și [editor de convergență](ConvergenceEvidencePublisher.java) | [Acceptarea dovezilor finale](../../../../../test/java/atf/eventuate/tests/support/acceptance/TerminalEvidenceReportAcceptance.java) și [acceptarea convergenței](../../../../../test/java/atf/eventuate/tests/support/acceptance/ConvergenceEvidenceReportAcceptance.java) |
| Martor SQL sau LIVE omis | [Editor încorporat](SqlEvidencePublisher.java) și [Editor LIVE](LiveEvidencePublisher.java) | [Acceptarea dovezilor SQL](../../../../../test/java/atf/eventuate/tests/support/acceptance/sql/SqlEvidenceReportAcceptance.java) și [Profilele artefactului LIVE](../../../../../test/java/atf/eventuate/tests/support/publication/LiveExpectedProfiles.java) |
| HTML există, dar aceeași poartă a refuzat-o. | [RunAudit](../publication/RunAudit.java) și [pachet de publicare](../publication/README.md) | [Contracte de publicare a porților](../../../../../test/java/atf/eventuate/tests/unit/publication/PublicationGateContractTest.java) |

<a id="run-and-invocation-lifecycle"></a>

## Rularea și ciclul de viață de invocare

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":18,"padding":8}}}%%
flowchart LR
    subgraph Owner["O singură clasă sau proprietar de suită"]
        direction TB
        Result["Fapte și comparații de fază"] -->|proiectează fiecare invocare| Session["Sesiunea de raport serial"]
        Session -->|scrie la închiderea sesiunii| HTML["Original HTML"]
        HTML -->|fișier închis hash| Receipt["Chitanță pentru rulare privată"]
    end
```

<details>
<summary><strong>Legendă — dovezi capturate și închiderea raportului</strong></summary>

- Adaptorul de test furnizează rezultate proaspete de configurare, corp și de rupere pentru fiecare invocare. Proprietarul selectat păstrează o sesiune de raport serial.
- Pachetul înregistrează datele capturate și face comparații evaluate. JUnit deține rezultatul invocării, iar închiderea raportului este verificată separat.
- Sesiunea de închidere precede validarea fișierelor și ataș privat. Poarta de calificare verifică ulterior artefactele originale împotriva așteptărilor independente.

</details>

<details>
<summary><strong>Referințe — ciclul de viață și proprietatea</strong></summary>

- [Porturi de producție și contract de afișare](../../../../../../../docs/reporting/ATF_Reporting_Consumer.md)
- [Calificarea în același regim](../../../../../../../docs/reporting/ATF_Publication_Gate.md)
- [Selectoare native](../../../../../../../docs/testing/ATF_Eventuate_Testing.md)

</details>

<a id="find-the-evidence-in-a-report"></a>

## Găsiți dovezile într-un raport

| Dovezi | Proiecție |
|---|---|
| HTTP | Schimb de informații încheiat sau terminal, disponibilitate și proveniență reale de răspuns |
| Convergență ordine | Ordine și stare declarată, istorie ordonată, motiv terminal și calendarul disponibil |
| SQL și Kafka | Încorporat sau LIVE Observațiile păstrează proveniența lor. SQL secțiunile interogării/rezultatelor rămân a [Criteriul de adoptare J0](../../../../../../../docs/feedback/libraries/ATF_Reporting_Consumer_Feedback.md#report-sql-steps-116). |
| Comparații și eșecuri | Afirme standard de colaps, un rezultat de fază și un diagnostic de execuție pentru o eroare în afara comparațiilor înregistrate |

Inspectați populațiile exacte, dezvăluirile, coloanele de tabel, rândurile finale, tastatura și navigarea Fails în ambele renders după modificări la această proiecție. [Afișare și inspecție](../../../../../../../docs/reporting/ATF_Reporting_Display_Contract.md) deține bugetele comune și criteriile de revizuire.

<a id="console-path"></a>

## Calea de consolare

Proprietarul JUnit emite ATF_REPORT_PATH absolut după ce a raportat închiderea atunci când politica sa de adnotare selectată o permite. [Reacții de integrare în consolă](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-console-path-79) urmărește decalajul de disabilitate globală separat al apelantului.
