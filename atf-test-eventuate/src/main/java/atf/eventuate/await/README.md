# Evenimente convergența ordinii

## Pe scurt

Acest pachet respectă un ordin până când se potrivește contractului cazului sau bugetul inițial expiră. Apelantul furnizează operațiunea de citire, intervalul de timp și de așteptare. Pachetul returnează observații comandate și emite un instantaneu terminal pentru o cursă admisă.

| Investigarea | Citiți mai întâi | Dovada de pornire |
|---|---|---|
| O citire a primit un buget proaspăt sau excesiv | [OrderAwaiter](OrderAwaiter.java) și [BoundedOrderReader](BoundedOrderReader.java) | [Teste de convergență bine stabilite](../../../../../test/java/atf/eventuate/tests/unit/live/BoundedConvergenceTest.java) |
| Citirea finală sau sincronizarea ei a dispărut. | [OrderConvergenceSnapshot](OrderConvergenceSnapshot.java) și [OrderConvergenceFailure](OrderConvergenceFailure.java) | [Testele privind dovezile de convergență](../../../../../test/java/atf/eventuate/tests/unit/EventuateConvergenceEvidenceTest.java) |
| Un rezultat așteptat nu este de acord cu o citire | [OrderContract](../validation/OrderContract.java) | [Componenta Convergență](../../../../../test/java/atf/eventuate/tests/component/EventuateConvergenceComponentTest.java) |

## Ce se termină cu o așteptare

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":18,"padding":8}}}%%
flowchart LR
    subgraph Wait["Un buget de observare"]
        direction TB
        Budget["Timpul rămas"] -->|pozitivă| Read["Citire și păstrare"]
        Budget -->|expirat| Deadline["Termen atins"]
        Read -->|meciuri în timp| Converged["Conversat"]
        Read -->|bugetul expirat| Deadline
        Read -->|nepotrivirea în timp| Pause["Pauză fixă"]
        Pause -->|verificare expirată| Budget
    end
```

<details>
<summary><strong>Legendă — observații și termenul-limită</strong></summary>

- Bucla repetă doar o citire. Fiecare citire primește timp rămas, și fiecare pauză este plafonată de același buget.
- Pachetul păstrează o citire completă înainte de măsurarea timpului scurs. Valoarea supraviețuiește unui eșec ulterior ceas cu sincronizare necunoscută.
- O citire de potrivire trebuie să se termine în cadrul bugetului. O excepție ceas, citit sau pauză se termină bucla și publică prefixul acceptat, atunci când este posibil.

</details>

<details>
<summary><strong>Referințe — apelant și proiecție capturată</strong></summary>

- [Termen limită LIVE și apelant](../live/LiveOrderScenario.java)
- [Tipuri de rezultate finale](OrderConvergenceSnapshot.java)
- [Proiecție de raport de eveniment](../reporting/README.md)

</details>

## Interpretează instantaneul terminal

| Extincția | Apelantul nativ primește |
|---|---|
| CONVERGED | Un rezultat convergent cu citiri ordonate și timpul scurs. |
| DEADLINE_REACHED | Un rezultat neconverged și orice citire completă. Apelantul LIVE decide cum acest rezultat nu reușește scenariul său. |
| CLOCK_FAILURE, READ_FAILURE sau PAUSE_FAILURE | Excepția inițială cu o imagine de terminal atașată. O eroare secundară de captare este suprimată. |
| Capturarea eșuează după un rezultat normal | Excepția de publicare poartă acea imagine evaluată. Citirea nu este niciodată repetată pentru raportarea reparațiilor. |

[Acceptarea raportului](../../../../../test/java/atf/eventuate/tests/support/acceptance/ConvergenceEvidenceReportAcceptance.java) verifică istoricul proiectat. [LIVE HTTP feedback](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-convergence-contract-86) urmărește restul dovada reală de transport.
