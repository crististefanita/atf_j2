# Compoziția LIVE Eventuate

## Pe scurt

Pachetul integrează HTTP, Kafka și citiri SQL independente pentru comenzi reale. LIVE necesită atf.eventuate.live.enabled=true și infrastructură pregătită explicit.

| Punct de intrare | Responsabilitate |
|---|---|
| [LiveSettings](LiveSettings.java) | Endpointuri explicite, cont cu drept de SELECT și bugete implicite de 15 s pentru execuție și 2 s pentru citire |
| [LiveDeadline](LiveDeadline.java) | Timpul rămas calculat monoton, fără reinițializare între citiri |
| [LiveLabSession](LiveLabSession.java) | Compoziția concretă pentru HTTP, Kafka, observații și curățare |
| [Contractul de disponibilitate](readiness/README.md) | Precondițiile în ordine și refuzul înainte de trimitere |
| [LiveHttpClient](LiveHttpClient.java) | O singură încercare HTTP și o singură trimitere POST pentru fiecare operațiune de client sau comandă, pe instanță, inclusiv la eșec |
| [Observația Kafka](kafka/README.md) | Poziția inițială, citire repetată în timp limitat și dovezi finale corelate |
| [LiveSqlWitness](sql/LiveSqlWitness.java) | Maparea schemei aplicației peste executorul SQL generic |
| [LiveOrderScenario](LiveOrderScenario.java) | Admitere, trimitere, observații finale și finalizare |
| [Curățarea datelor cazului](cleanup/README.md) | Apartenența exactă a datelor, incertitudinea și citirea de control după commit |

## O singură modificare și observații în timp limitat

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["Execuție LIVE"]
        direction TB
    Prepare["Disponibilitate Kafka, HTTP, CDC și SQL"] -->|validează toate precondițiile înainte de trimitere| Post["POST pentru client sau comandă"]
    Post -->|trimite o dată per operațiune| Read["Observă comanda prin GET"]
    Read -->|repetă până la starea finală în timpul rămas| Read
    Read -->|confirmă starea finală conform contractului| Kafka["Evenimente pentru comandă și client"]
    Kafka -->|folosește același timp rămas| SQL["SELECT independent"]
    SQL -->|furnizează rândurile mapate| Result["Verificările cazului"]
    end
```

<details>
<summary><strong>Legendă — trimitere și termen-limită</strong></summary>

- Scenariul capturează offseturile de la capătul partițiilor Kafka înainte de trimitere. Cazul clientului necunoscut sare peste crearea clientului și trimite POST-ul comenzii o singură dată.
- Numai observația GET se repetă. Pregătirea, HTTP, Kafka și SQL consumă același buget inițial, iar un eșec de citire sau publicare păstrează regula de trimitere unică.
- După deschiderea laboratorului, finalizarea rulează la succes și la eșec. Curățarea folosește limita de citire existentă.
- Efectele încă în așteptare păstrează verdictul UNCERTAIN pentru reconciliere explicită.

</details>

<details>
<summary><strong>Referințe — implementare și verificare</strong></summary>

- [Scenariul LIVE](LiveOrderScenario.java)
- [Timpul rămas](LiveDeadline.java)
- [Controlul modificărilor HTTP](LiveHttpClient.java)
- [Cauza originală și finalizarea](LiveCompletion.java)
- [Criteriile aplicației](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01)

</details>

## Dovezi și puncte de refuz

| Etapă | Dovezi păstrate |
|---|---|
| Înainte de POST | Offseturile inițiale Kafka, disponibilitatea serviciilor pentru clienți și comenzi și a CDC, structura SQL, permisiunile, referința necunoscută și autoritatea de curățare |
| Eșec HTTP sau de convergență | Schimbul capturat, prefixul acceptat, observația sau eroarea terminală și cauza originală |
| Observația Kafka | Atribuirea explicită, grupul izolat și identitățile finale corelate ale agregatelor. Commitul offseturilor și crearea automată a topicurilor sunt dezactivate. |
| Observația SQL | Identitatea exactă și maparea DECIMAL printr-un cont cu drept de SELECT. Curățarea folosește permisiuni separate și limitate. |
| Finalizare | Curățarea datelor cazului, dovada Kafka finală și eliberarea resurselor. Un eșec secundar rămâne atașat cauzei principale. |

[Cohorta pregătită](../../../../../../../docs/reporting/ATF_Publication_Gate.md#validated-cohort) consemnează selecțiile LIVE încheiate. Rămân deschise [disponibilitatea la pornire la rece](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) și [limitele de retenție Kafka](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-kafka-capture-121).
