# Eventuate fixture message evidence

## At a glance

This package describes simulated deliveries and independently supplied order effects. The [message evidence contract](../validation/MessageEvidenceContract.java) evaluates both against the case's declared message, order and amount.

| Input | Check |
|---|---|
| [MessageDelivery](MessageDelivery.java) | At least two deliveries share the expected message and order IDs and the OrderCreated type. Each has a distinct positive fixture ordinal. |
| [OrderEffects](OrderEffects.java) | The same order has one reservation for the expected amount and both business and projection state are APPROVED. |
| Evaluation | Completeness, single effect and convergence all pass before the fixture evidence is accepted. |

## Verification

Start with the [message component](../../../../../test/java/atf/eventuate/tests/component/EventuateMessageEvidenceComponentTest.java) and the [report acceptance matrix](../../../../../test/java/atf/eventuate/tests/support/acceptance/EventuateReportAcceptance.java). The matrix keeps the duplicate-effect failure visible and checks the exact invocation and report profile.

MOCK_EVENT_FEED identifies fixture deliveries. [LIVE Kafka observation](../live/kafka/README.md) records broker positions, while [upstream idempotency](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-idempotency-02) requires actual repeated deliveries and independent durable effects.
