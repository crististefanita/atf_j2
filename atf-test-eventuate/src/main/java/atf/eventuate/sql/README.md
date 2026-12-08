# Eveniment martor JDBC

## Pe scurt

Acest pachet citește efectele rezervării din schema de fixare încorporat. Martorul JDBC deschide o conexiune cititor și cazul furnizează efecte așteptate independente.

## Două rute JDBC

| Calea de administrare | Citire și proiecție | Efecte preconizate |
|---|---|---|
| H2 încorporat | [JdbcOrderEffectsReader](JdbcOrderEffectsReader.java) execută un SELECT parametrizat prin comanda ID și publică SqlEffectsSnapshot. | [ReservationEffectContract](ReservationEffectContract.java) verifică integralitatea, comanda ID, cardinalitate, creditul exact și de stat. |
| Aplicare MySQL | [LiveSqlWitness](../live/sql/LiveSqlWitness.java) utilizează [atf-sql](../../../../../../../atf-sql/README.md) pentru două SELECTs la un termen limită rămas, apoi proiecte pentru ordine și rânduri de rezervare. | [LiveOrderChecks](../../../../../test/java/atf/eventuate/tests/e2e/support/LiveOrderChecks.java) compară identitățile, cantitățile și efectele specifice aplicațiilor. |

## Ce supraviețuiește unui eșec

- Eșec înglobat păstrează rândurile acumulate înainte de eșec. Dacă publicarea că instantaneu, de asemenea, nu reușește, eroarea de citire originală rămâne primară.
- Proiecția LIVE păstrează textul de interogare și legăturile numerice, rândurile cartografiate și textul de eșec. Imaginile de execuție brute ordonate sunt încă un [Criteriul SQL deschis](../../../../../../../docs/feedback/runtime/ATF_SQL_Feedback.md#sql-application-witness-118).

## Verificare

| Întrebare | Proprietar nativ |
|---|---|
| Sunt vizibile efectele de fixare printr-o conexiune separată după comitere, și ce rămâne după răsturnare sau refuz? | [Componenta tranzacției](../../../../../test/java/atf/eventuate/tests/component/sql/EventuateSqlTransactionComponentTest.java) |
| Se mențin așteptările privind identitatea și efectele distincte în ceea ce privește livrarea repetată a elementelor? | [Componentă de identitate](../../../../../test/java/atf/eventuate/tests/component/sql/EventuateSqlIdentityComponentTest.java) |
| Eșecul își păstrează cauza inițială și raportează dovezi? | [Componenta de eșec](../../../../../test/java/atf/eventuate/tests/component/sql/EventuateSqlFailureComponentTest.java) |
| A fost schema de aplicare reală și martorul exercitat? | [Cohortă LIVE preparată](../../../../../../../docs/reporting/ATF_Publication_Gate.md#validated-cohort) |

Constrângerea H2 UNIQUE aparține dispozitivului. [Idempotență în amonte](../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-idempotency-02) necesită livrare reală și efecte independente.
