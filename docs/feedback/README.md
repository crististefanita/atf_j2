# Criterii de îmbunătățire J2

## Pe scurt

Acest registru se află în goluri deschise, deținute. Comportament stabil aparține în contractele de proiect/modul; chitanțe de execuție istorică rămân separate. Scoruri prioritare măsoară ordinea de acțiune, mai degrabă decât un scor de calitate a modulului demonstrat.

| Responsabilitate | Criterii de proprietar |
|---|---|
| Aplicare și infrastructură | [Timp de execuție](runtime/README.md) |
| Biblioteci publicate și adoptare | [Biblioteci](libraries/README.md) |
| Documentație și proveniență | [Calitate](quality/README.md) |

## Ordinea de acțiune curentă

| Prioritate / 100 | Criteriul | Impact și dovadă lipsă |
|---|---|---|
| 90 | [EVT-LOCAL-01](runtime/ATF_Eventuate_Feedback.md#evt-local-01) | Prelungirea primei cereri și cohorta de aplicații reale complete |
| 88 | [EVT-IDEMPOTENCY-02](runtime/ATF_Eventuate_Feedback.md#evt-idempotency-02) | Două livrări cu un efect real independent; depinde de disponibilitatea cererii |
| 85 | [SQL-APPLICATION-WITNESS-118](runtime/ATF_SQL_Feedback.md#sql-application-witness-118) | Schema corectă și păstrarea probelor brute-în-domeniu |
| 84 | [EVT-KAFKA-CAPTURE-121](runtime/ATF_Eventuate_Feedback.md#evt-kafka-capture-121) | Cheile, câmpurile de plic și dovezile agregate reținute |
| 84 | [SETUP-PRIMARY-FAILURE-87](runtime/ATF_Setup_Feedback.md#setup-primary-failure-87) | Păstrați prima eroare dacă și primirea/închiderea nu reușește |
| 82 | [SQL-DIAGNOSTIC-CAPTURE-120](runtime/ATF_SQL_Feedback.md#sql-diagnostic-capture-120) | Diagnostice capturate fără a înlocui obiectul aruncat |

## Disciplina de închidere

Un criteriu denumeste un contraexemplu observabil, proprietate, comportament necesar si probe independente de inchidere. Mentineti prima rula esuata vizibila; un PASS nu il sterge. Nu echivalati MOCK/ H2/sintetic cu acceptarea aplicatiei.

J0 detine implementarea producatorului/regresii native. J2 detine oracole de aplicatie, adaptoare si adoptie binara. Nu se aplica nici o penalizare a numerelor de module sau cerere de adaugare a modulelor de browser pentru J2.

- [Controalele privind schimbarea de încercare](../governance/ATF_Test_Changes_Baseline.md) autorizează căi protejate exact împotriva unei baze Git reale.
- Acestea sunt separate de implementarea TODOs și de dovada că o comandă a trecut.
