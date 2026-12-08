# Dovezi de mesagerie Eventuate din date de test

## Pe scurt

Acest pachet descrie livrările simulate și efectele de comandă furnizate independent. [contract de dovadă a mesajului](../validation/MessageEvidenceContract.java) evaluează atât în raport cu mesajul, ordinea și suma declarate ale cazului.

| Intrare | Verificat |
|---|---|
| [MessageDelivery](MessageDelivery.java) | Cel puțin două livrări partajează mesajul preconizat și comanda IDs și tipul OrderCreated . Fiecare dintre acestea are un ordinal de fixare pozitiv distinct. |
| [OrderEffects](OrderEffects.java) | Același ordin are o rezervare pentru suma preconizată, iar atât starea de afaceri și proiecție sunt APPROVED. |
| Evaluare | Completitatea, efectul unic și convergența trec toate înainte de acceptarea dovezilor de fixare. |

## Verificare

Începe cu [componentă mesaj](../../../../../test/java/atf/eventuate/tests/component/EventuateMessageEvidenceComponentTest.java) și [matricea de acceptare a raportului](../../../../../test/java/atf/eventuate/tests/support/acceptance/EventuateReportAcceptance.java). Matricea păstrează eșecul dublu-efect vizibil și verifică invocarea exactă și profilul de raport.

MOCK_EVENT_FEED identifică livrările de echipamente. [Observare LIVE Kafka](../live/kafka/README.md) înregistrează poziții de broker, în timp ce [idepotență în amonte](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-idempotency-02) necesită livrări repetate reale și efecte durabile independente.
