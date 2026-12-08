# Domeniul și responsabilitățile ATF J2

## Pe scurt

J2 detine SQL, Validare, Setare, Eventuate si Teste ca cinci module locale. Inventarul sursa este explicit; modulele lipsă nu pot reduce în tăcere o verificare necesară.

| Suprafață | Deținut aici. | Limite |
|---|---|---|
| Afaceri | Evenimentul așteptărilor, corelații și adaptoare | Saga, deducția și CQRS rămân comportamentele aplicaționale. |
| JDBC | Citiri generice și valori captate imuabile | Configurarea șoferului și schema de aplicare aparțin consumatorului. |
| Laborator | Scenarii și profiluri de proprietate explicite | Motorul existent și resursele externe sunt conservate. |
| Guvernanță | Ambalaje locale, dispozitive de fixare și selectarea regulii necesare | Algoritmii partajați provin din Kitul de Guvernanță fizică JAR. |

## Platforma externă

[lib](../../lib/README.md) deține perechile fizice actuale și [Origine](../../lib/library-provenance.json). Core, Reporting, Console, Mock, Test Kit și testul de conducere Kit sursă/anativ la producătorul lor.

## Limitele probelor

- MOCK califică transportul și comportamentul contractual, mai degrabă decât procesarea broker.
- H2 califică martorul încorporat și tranzacțiile, mai degrabă decât schema de aplicare sau deduplicare.
- Sondele sintetice Kafka/MySQL se califică pentru calea lor de infrastructură selectată; acceptarea aplicației necesită scenariul real al serviciului/CDC .
- O suită LIVE declarat sau compilat nu stabilește o rulare E2E de succes.

[Criterii de aplicare deschise](../feedback/runtime/ATF_Eventuate_Feedback.md) numeste dovada lipsa. [Construiește siguranță](../execution/ATF_Build_And_Execution_Safety.md) guverneaza executia.
