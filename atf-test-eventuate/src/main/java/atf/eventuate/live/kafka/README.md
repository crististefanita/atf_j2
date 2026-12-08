# Evenimentează observarea Kafka

## Pe scurt

Acest pachet citește subiecte de aplicare de la o bază capturat înainte de POST. Acesta returnează coordonatele broker și decodat evenimente Eventuate. Scenariul LIVE deține expediere, rezultatele așteptate și termenul limită rămas.

| Investigarea | Citiți mai întâi | Dovada de pornire |
|---|---|---|
| Un subiect lipsă, buget compensat sau epuizat greșit | [KafkaObserver](KafkaObserver.java) și [KafkaClientSettings](KafkaClientSettings.java) | [Contractul de observare](../../../../../../test/java/atf/eventuate/tests/unit/live/KafkaObserverContractTest.java) |
| Un plic malformat sau o identitate pierdută a brokerului | [EventuateKafkaDecoder](EventuateKafkaDecoder.java) și [KafkaEvidence](KafkaEvidence.java) | [Contractul de observare](../../../../../../test/java/atf/eventuate/tests/unit/live/KafkaObserverContractTest.java) |
| O comandă fără răspuns de client de potrivire | [KafkaCorrelation](KafkaCorrelation.java) | [Contractul de corespondență](../../../../../../test/java/atf/eventuate/tests/unit/live/kafka/KafkaCorrelationContractTest.java) |

## Ce completează observarea

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    subgraph Scope["Domeniul de aplicare al observatorului"]
        direction TB
        Baseline["Offset-uri finale pre-POST"] -->|Setează poziția de pornire| Poll["Sondaj limitat"]
        Poll -->|decodează și păstrează| Events["Evenimente capturate"]
        Events -->|fapte privind furnizarea de date| Correlation["Corelație"]
        Case["Ordinea preconizată și clientul"] -->|identitatea și tipurile de furnizare| Correlation
        Correlation -->|toate cele trei meciuri| Witness["Martor Kafka în terminal"]
    end
```

<details>
<summary><strong>Legendă — compensare și corelare</strong></summary>

- Observatorul atribuie partiții existente explicit și începe la offset-uri de final înregistrate. Auto-commit și topic de auto-creare sunt dezactivate.
- Un meci are nevoie de OrderCreatedEvent și evenimentul de comandă terminal așteptat. De asemenea, are nevoie de evenimentul clientului așteptat cu o componentă de potrivire orderId în sarcina utilă.
- Graficul arată dependențe de date. Polling consumă termenul rămas inițial, iar scenariul păstrează prefixul acceptat atunci când observarea nu reușește.

</details>

<details>
<summary><strong>Referințe — configurare și dovadă</strong></summary>

- [Orchestrarea scenariilor](../LiveOrderScenario.java)
- [Corelația terminalului](KafkaCorrelation.java)
- [Dovezile de cerere pregătite](../../../../../../../../docs/reporting/ATF_Publication_Gate.md#validated-cohort)

</details>

## Limitele probelor

| Suprafață | Semnificație |
|---|---|
| Subiect, partiție și compensare | Poziția de broker observat. MOCK_EVENT_FEED utilizează opțiuni de fixare. |
| Lungime număr și valoare | Observatorul refuză un record dincolo de 1,000 evenimente reținute. Decodorul refuză valori și plicuri nule deasupra caracterelor 65,536 . |
| Reținerea cheii și a agregatelor | [Criteriul de captură deschisă](../../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-kafka-capture-121) acoperă restul limitelor de octet și câmp. |
| Consumul de aplicație | Atribuirea manuală a observatorului nu spune nimic despre disponibilitatea grupului de consumatori de aplicații sau manipularea duplicatelor. |

Continuați cu [Compoziția LIVE](../README.md) pentru admitere, SQL independent și curățare.
