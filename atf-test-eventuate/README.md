# Eveniment

## Pe scurt

Evenimentul detine scenarii de comanda si martori independenti, cu MOCK ca implicit. Main conține adaptoare reutilizabile. Test conține cabluri JUnit , dispozitive deterministe și așteptări de caz.

| Limite | Responsabil |
|---|---|
| [Client API](src/main/java/atf/eventuate/api/EventuateApiClient.java) | Transport finit MOCK și o cusătură explicită a compoziției executatorului |
| [Convergență ordine](src/main/java/atf/eventuate/await/README.md) | Bugetul rămas, citire ordonată și istorie terminală |
| [Dovezi de mesaj](src/main/java/atf/eventuate/messaging/README.md) | Identități de fixare, livrări distincte și efecte independente |
| [Martor SQL încorporat](src/main/java/atf/eventuate/sql/README.md) | JDBC citește independent de scriitorul de fixare |
| [Compoziția LIVE](src/main/java/atf/eventuate/live/README.md) | HTTP, pozițiile Kafka și cartografierea SQL aplicație |
| [Proiecție de raportare](src/main/java/atf/eventuate/reporting/README.md) | Proprietar de raport serial, probe de fază și închide înainte de calificare |
| [Revizuirea probelor capturate](src/main/java/atf/eventuate/review/README.md) | Admiterea numai-read a MOCK HTML și XML original |
| [Calificarea în materie de publicare](src/main/java/atf/eventuate/publication/README.md) | Probe native, profiluri independente de raport și copii de citire publice |

## Rularea și ciclul de viață de invocare

Urmați [raportați ciclul de viață de proiecție](src/main/java/atf/eventuate/reporting/README.md#run-and-invocation-lifecycle) de la dovezi de invocare la HTML original și aceeași chitanță-run.

## Alegeți traseul de probe

[harta de selecție nativă](../docs/testing/ATF_Eventuate_Testing.md) distinge MOCK și H2, sonda de infrastructură sintetică și acceptarea reală a aplicațiilor.

## Selecții native

~~~powershell
mvn -B -ntp -pl atf-test-eventuate -am "-Dtest=EventuateComponentSuite,EventuateSqlComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~

Rulați de la un checkout TMP deținut. Utilizați [harta de verificare a proprietarului raportului](src/main/java/atf/eventuate/reporting/README.md) pentru verificările corespunzătoare Extent / Fallback.

## LIVE admitere și curățare

[Atlas LIVE](src/main/java/atf/eventuate/live/README.md) urmeaza admiterea, POSTsuni-dispersie, limitat GETs, martori terminali si detinut-data curatare. [Configurare](../atf-setup/README_Eventuate.md) prevederi explicite si nu trece prin Maven.

Utilizați [selecții native](../docs/testing/ATF_Eventuate_Testing.md) și [cohortă calificată](../docs/reporting/ATF_Publication_Gate.md#validated-cohort) pentru a distinge rezultatele testului pregătit de [Criteriul de pornire la rece deschisă](../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01).

## Revizuirea dovezilor locale

Controalele [Pilot LangGraph](../atf-tests/src/test/review/README.md) au captat dovezi MOCK . [pachet de publicare](src/main/java/atf/eventuate/publication/README.md) califică artefactele originale ale unei rulări explicite LIVE .
