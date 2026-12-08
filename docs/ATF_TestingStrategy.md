# Strategia de testare J2

## Pe scurt

<!-- atf:test-strategy-owner -->

Aceasta este strategia J2 normativă unică. [ghid de execuție](testing/ATF_Testing_Guide.md) selectează comenzi; modul/pachetul READMEs contracte proprii detaliate. Testele platformei publicate rămân la J0, în timp ce J2 își califică propriile adaptoare și oracule.

## Alegeți limita de probe

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["Limitele probelor"]
        direction TB
    Scope["Întrebare în curs de încercare"] -->|comportament determinist| Component["MOCK / Componenta H2"]
    Scope -->|infrastructura reală a clienților| Integration["Integrarea Kafka / SQL"]
    Scope -->|Saga business și CDC| App["Cererea E2E pregătită"]
    Component -->|se califică numai pentru echipamente| Audit["Comparații și rapoarte deținute"]
    Integration -->|califică ruta selectată| Audit
    App -->|necesită dovezi reale de cerere| Audit
    end
```

<details>
<summary><strong>Legendă — nivelul de încercare și domeniul de aplicare actual</strong></summary>

- Ramurile aleg o limită de verificare; ele nu upgrade un fel de dovezi în altul. Valorile așteptate independente rămân deținute de caz.
- Componentele MOCK/H2 și guvernanța rulează la nivel local fără un emulator. Infrastructura și căile de aplicare actuale necesită resurse explicite de opt-in și pregătite.
- Laboratorul pregătit are o cohortă de aplicații calificate. Acceptarea completă, inclusiv un start rece curat rămâne NOT RUN.

</details>

<details>
<summary><strong>Referințe — punerea în aplicare și verificarea</strong></summary>

- [Selecții locale](testing/ATF_Testing_Guide.md)
- [Apartamente de evenimente](../atf-test-eventuate/src/test/java/atf/eventuate/tests/suites)
- [Închiderea cererii](feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01)

</details>

## Straturi de probe

| Strat | Observare și limită | Acceptarea cererii |
|---|---|---|
| Unitate | Politica locală pură, fără ciclul de viață extins obligatoriu | Nicio acceptare externă |
| Componenta MOCK | Finite API/mesaj, valori așteptate independente și aserțiuni înregistrate | Numai contractul determinant |
| Componentă SQL încorporată | H2 cu martor independent JDBC și efecte de tranzacție | Numai schema de fixare |
| Integrarea infrastructurii | Poziții reale Kafka și efecte sintetice MySQL cu chitanțe istorice separate | Numai calea de infrastructură |
| Saga aplicației | NOT RUN | Acceptarea completă include criteriul de pornire la rece nerezolvată |
| Saga preparată în laborator | Calificat | HTTPactual, Kafka și SQL sunt de acord cu trei cazuri individual și în funcție de suită în ambele randere |

## Execuția și proprietatea

- Rulați clasele afectate individual și prin suita lor primară declarată.Artefactele componente/E2E păstrează comparații evaluate, eșecuri originale și dovezi expandabile; testele unitare au o obligație distinctă.
- Captura Kafka sfârșit compensații înainte de expediere. POST per mutație; numai cele delimitate se află în converg în termenul existent. SQL Martorii nu refolosesc niciodată legătura sau reluarea scriitorului SELECT pentru redare.
- Utilizați datele deținute și opt-in explicit pentru infrastructura reală. Păstrați containere străine și motorul de funcționare intact; un refuz de memorie nu este succesul aplicației.
- Inspectați atât Extent / Fallback pentru profilul de consum adoptat. Calificarea nativă a producătorului nu înlocuiește acceptarea J2 sau certifica o saga completă.

## Închidere și limite

[Criterii de participare](feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) definește disponibilitatea, schema, curățarea și aprobarea/credit-refusal / necunoscut-client dovada. [Criterii SQL](feedback/runtime/ATF_SQL_Feedback.md) păstrează fidelitatea brută-în-domeniu și negativele adoptate-șofer.

Citiți [cohortă pregătită calificată](reporting/ATF_Publication_Gate.md#validated-cohort) pentru dovezile reale și [Criteriul de eventuare](feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) pentru lucrările de pornire la rece.

[Indexul documentației](README.md) · [Guvernanța nativă](../atf-tests/README.md)
