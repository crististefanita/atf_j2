# Evenimente selecții native

## Pe scurt

Eventuatul păstrează separat MOCKdeterministic, SQL încorporat și pregătit suite LIVE separate. Fiecare invocare deține valori așteptate, fapte de fază-scop și comparații auditabile.

| Intrare | Responsabilitate selectată | Identitatea probelor |
|---|---|---|
| [EventuateComponentSuite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateComponentSuite.java) | API, dispozitive de convergență și de afișare a mesajelor | Trasee finite MOCK și ordinale de fixare MOCK_EVENT_FEED |
| [EventuateSqlComponentSuite](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateSqlComponentSuite.java) | Vizibilitatea tranzacției, identitatea și defecțiunile JDBC | Schema de fixare H2 integrată |
| [Sondă de infrastructură](../../atf-setup/README_Eventuate.md) | Conectivitate și corelare reală Kafka/MySQL | Eveniment de afaceri sintetic |
| [Eveniment LiveE2eSuit](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites/EventuateLiveE2eSuite.java) | Aprobarea, creditul insuficient și clientul necunoscut | Aplicație HTTP, terminal Kafka și independent SQL |

## Dovezi finale

| Preocupare | Proprietar contractual |
|---|---|
| Terminal HTTP sau raportează că lipsesc dovezi | [Proiecție de raportare](../../atf-test-eventuate/src/main/java/atf/eventuate/reporting/README.md) |
| O citire nu a convers sau pierdut calendarul său | [Convergență ordine](../../atf-test-eventuate/src/main/java/atf/eventuate/await/README.md) |
| O citire sau o curățare independentă SQL a eșuat | [Evenimentul JDBC martori](../../atf-test-eventuate/src/main/java/atf/eventuate/sql/README.md) și [deținut de curățare](../../atf-test-eventuate/src/main/java/atf/eventuate/live/cleanup/README.md) |

## Matrici de artefact

Selectați clase individuale sau o suită explicit. [harta de verificare a proprietarului raportului](../../atf-test-eventuate/src/main/java/atf/eventuate/reporting/README.md) identifică profiluri de artefact independente și comenzi pentru fiecare cale de probă.

## Acceptarea cererii

Cazurile LIVE pregătite necesită service real/ disponibilitateaCDC , cartografierea schemei de aplicare și corelarea independentă Kafka/SQL . Un eveniment broker sintetic sau un dispozitiv H2 nu poate închide [EVT-LOCAL-01](../feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01).

Utilizați [catalogul dovezilor](ATF_Evidence_Catalog.md) pentru a compara rulatoarele nominale originale, refuzurile de pregătire controlate și curățare după un eșec nativ.
