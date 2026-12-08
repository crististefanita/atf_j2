# Limitele integrării Eventuate

## Pe scurt

J2 testează Eventuate prin HTTP, Kafka și SQL reale, într-un laborator pregătit. [Cohorta calificată](../reporting/ATF_Publication_Gate.md#validated-cohort) acoperă cele trei rezultate posibile ale comenzii.

## Cum se verifică independent o comandă LIVE

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    IDs["Comanda și clientul cazului"] -->|interoghează comanda| Http["Stare HTTP"]
    IDs -->|corelează evenimentele finale| Kafka["Evenimente Kafka"]
    IDs -->|citește rândurile confirmate| Sql["Observație SQL"]
    Http -->|compară starea| Checks["Aserțiuni independente"]
    Kafka -->|compară identitățile| Checks
    Sql -->|compară efectele| Checks
```

<details>
<summary><strong>Legendă — admiterea și ordinea observațiilor</strong></summary>

- Săgețile arată cum ajung faptele în aserțiuni. Scenariul citește HTTP, apoi Kafka, apoi SQL, în limita de timp stabilită la pornire.
- După admitere se înregistrează offseturile de la capătul partițiilor Kafka și se trimite fiecare POST o singură dată. Cazul clientului necunoscut trimite doar POST-ul pentru comandă.
- Așteptările testului definesc rezultatul. HTTP, Kafka și SQL furnizează observații distincte pentru aserțiuni.

</details>

<details>
<summary><strong>Referințe — compoziție și observații</strong></summary>

- [Orchestrarea scenariului](../../atf-test-eventuate/src/main/java/atf/eventuate/live/LiveOrderScenario.java)
- [Corelarea evenimentelor finale Kafka](../../atf-test-eventuate/src/main/java/atf/eventuate/live/kafka/KafkaCorrelation.java)
- [Observația independentă prin JDBC](../../atf-test-eventuate/src/main/java/atf/eventuate/live/sql/LiveSqlWitness.java)
- [Definirea comparațiilor așteptate](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/e2e/support/LiveOrderChecks.java)

</details>

## Ce se păstrează la eșec

| Situație | Dovezi și curățare |
|---|---|
| Verificarea de disponibilitate refuză execuția | Păstrați cauza refuzului și dovada celor zero cereri de business trimise. |
| S-a încercat modificarea datelor | Urmăriți doar comanda și clientul acelui caz. Curățarea consemnează incertitudinea dacă apartenența datelor după efectele finale rămâne neconfirmată. |
| Eșuează o observație sau o aserțiune | Păstrați dovezile capturate și cauza originală. Eșecurile secundare de finalizare rămân atașate acelei cauze. |
| Scenariul se încheie | Confirmați prin commit curățarea verificată a datelor cazului înainte de calificarea invocării reușite pentru publicare. |

[Runtime-ul LIVE și curățarea](../../atf-test-eventuate/src/main/java/atf/eventuate/live/README.md) definesc limitele curățării. [Calificarea raportului](../reporting/ATF_Publication_Gate.md) verifică artefactele originale.

## Unde se investighează

| Situație investigată | Ghid |
|---|---|
| Invocarea s-a oprit înainte de POST | [Verificările de disponibilitate](../../atf-test-eventuate/src/main/java/atf/eventuate/live/readiness/README.md) |
| Evenimentele comenzii și clientului nu s-au corelat | [Observația Kafka](../../atf-test-eventuate/src/main/java/atf/eventuate/live/kafka/README.md) |
| O citire JDBC sau o comparație de domeniu a eșuat | [Observațiile SQL pentru Eventuate](../../atf-test-eventuate/src/main/java/atf/eventuate/sql/README.md) și [captura SQL generică](../../atf-sql/README.md) |
| O operațiune trimisă are un rezultat incert | [Curățarea datelor cazului](../../atf-test-eventuate/src/main/java/atf/eventuate/live/cleanup/README.md) |
| Laboratorul trebuie pregătit | [Rețeta de configurare](../../atf-setup/README_Eventuate.md) |

Cohorta a verificat disponibilitatea CDC și schema fixată a aplicației. [Feedbackul](../feedback/runtime/ATF_Eventuate_Feedback.md) urmărește criteriile de pornire la rece, livrare duplicată și CQRS.
