# Capturarea dovezilor

## Pe scurt

Capturați o dată la limita de execuție, înainte de redare. Păstrați rezultatul nativ, cauza originală și proveniența observată independent inspectable.

| Dovezi | Identitatea necesară |
|---|---|
| HTTP | Cerere, disponibilitate răspuns, istoric încercare și sursă |
| Convergență | Ordinea prevăzută, bugetul limitat, citire ordonată și motiv terminal |
| JDBC | Executie ID, legaturi tastate, coloane/reverse comandate, stare de completari si curatare |
| KafkaCity in Germany | Numărul de referință al observatorului, topic/partiție/offset și mesajul corelat/ IDs |

## Publicarea

- Observații privind domeniul de aplicare al invocării și etapei lor efective.
- Nu recitiți SQL sau nu repetați o cerere de completare a unui organism de raportare lipsă.
- Păstrați o imagine finală atunci când executarea nu reușește; atașați erorile secundare de colectare/publicare fără a înlocui originalul.
- Păstrați ordonatoarele MOCK distincte de offset-uri broker și efecte de fixare distincte de persistența aplicației.

[Proiecție de raport de eveniment](../../atf-test-eventuate/src/main/java/atf/eventuate/reporting/README.md) deține maparea de fază. [Convergență ordine](../../atf-test-eventuate/src/main/java/atf/eventuate/await/README.md) deține instantaneul terminal, iar [SQL](../../atf-sql/README.md) deține captura generică JDBC .
