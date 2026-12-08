# Eventuate Kafka observation

## At a glance

This package reads application topics from a baseline captured before POST. It returns broker coordinates and decoded Eventuate events. The LIVE scenario owns dispatch, expected outcomes and the remaining deadline.

| Investigating | Read first | Starting proof |
|---|---|---|
| A missing topic, wrong offset or exhausted budget | [KafkaObserver](KafkaObserver.java) and [KafkaClientSettings](KafkaClientSettings.java) | [Observer contract](../../../../../../test/java/atf/eventuate/tests/unit/live/KafkaObserverContractTest.java) |
| A malformed envelope or lost broker identity | [EventuateKafkaDecoder](EventuateKafkaDecoder.java) and [KafkaEvidence](KafkaEvidence.java) | [Observer contract](../../../../../../test/java/atf/eventuate/tests/unit/live/KafkaObserverContractTest.java) |
| An order with no matching customer reply | [KafkaCorrelation](KafkaCorrelation.java) | [Correlation contract](../../../../../../test/java/atf/eventuate/tests/unit/live/kafka/KafkaCorrelationContractTest.java) |

## What completes observation

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    subgraph Scope["Observer scope"]
        direction TB
        Baseline["Pre-POST end offsets"] -->|set starting position| Poll["Bounded polling"]
        Poll -->|decode and retain| Events["Captured events"]
        Events -->|supply facts| Correlation["Correlation"]
        Case["Expected order and customer"] -->|supply identity and types| Correlation
        Correlation -->|all three match| Witness["Terminal Kafka witness"]
    end
```

<details>
<summary><strong>Legend — offsets and correlation</strong></summary>

- The observer assigns existing partitions explicitly and starts at recorded end offsets. Auto-commit and topic auto-creation are disabled.
- A match needs OrderCreatedEvent and the expected terminal order event. It also needs the expected customer event with a matching integral orderId in the payload.
- The graph shows data dependencies. Polling consumes the original remaining deadline, and the scenario retains the accepted prefix when observation fails.

</details>

<details>
<summary><strong>References — configuration and proof</strong></summary>

- [Scenario orchestration](../LiveOrderScenario.java)
- [Terminal correlation](KafkaCorrelation.java)
- [Prepared application evidence](../../../../../../../../docs/reporting/ATF_Publication_Gate.md#validated-cohort)

</details>

## Evidence limits

| Surface | Meaning |
|---|---|
| Topic, partition and offset | Observed broker position. MOCK_EVENT_FEED uses fixture ordinals. |
| Count and value length | The observer refuses a record beyond 1,000 retained events. The decoder refuses null values and envelopes above 65,536 characters. |
| Key and aggregate retention | [Open capture criterion](../../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-kafka-capture-121) covers remaining byte and field limits. |
| Application consumption | The observer's manual assignment says nothing about the application consumer group's readiness or duplicate handling. |

Continue with [LIVE composition](../README.md) for admission, independent SQL and cleanup.
