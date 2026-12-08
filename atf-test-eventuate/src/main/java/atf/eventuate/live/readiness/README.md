# disponibilitatea LIVE pentru evenimente

## Pe scurt

Readiness admite o cerere pregătită de invocare înainte de orice afacere POST. [LiveReadiness](LiveReadiness.java) deține verificările necesare și dovezile comandate. [LiveLabSession](../LiveLabSession.java) furnizează sonde reale.

| Ordinea de admitere | Observare necesară |
|---|---|
| 1. KAFKA | Subiecte existente de comandă/client și un compensat final care poate fi căutat pentru fiecare partiție atribuită |
| 2–3. ORDERS_HTTP și CUSTOMERS_HTTP | Ambele criterii de evaluare a stării de sănătate a serviciilor răspund cu succes |
| 4. CDC_HTTP | disponibilitatea CDC , inclusiv verificarea sa de lider |
| 5–6. SQL_SCHEMA și SQL_READER | Proiecții compatibile goale și autoritatea de martor numai SELECTverificată |
| 7. UNKNOWN_CUSTOMER_ABSENT | Nu există referința anonimă fixă a clientului |
| 8. CLEANUP_AUTHORITY | Cont separat cu autoritatea cu domeniu de aplicare necesară pentru curățarea de proprietate |

## Interpretează o fotografie

| Observare | Dovezi și consecințe |
|---|---|
| Fiecare verificare necesară apare o dată și trece | Scenariul poate fi efectuat în urma trimiterii sale planificate. |
| O sondă sau un termen limită nu reușește | Instantaneu păstrează prefixul de succes și cecul eșuat. Mai târziu, controalele nu au rulat. |
| De asemenea, publicația de fotografiere nu a reușit | Eșecul inițial al pregătirii rămâne principal, cu eroarea de capturare suprimată. |
| O invocare reală este refuzată înaintea oricărei afaceri POST | Poarta de publicare poate înregistra aplicația NOT_RUN atunci când este verificată identitatea de invocare. |

[Contract de pregătire](../../../../../../test/java/atf/eventuate/tests/unit/live/readiness/LiveReadinessContractTest.java) califică porțile comandate și căile de expediere zero cu intrări controlate. [Cohortă preparată](../../../../../../../../docs/reporting/ATF_Publication_Gate.md#validated-cohort) înregistrează adevăratul refuz cu punct închis. [Criteriul de pornire la rece](../../../../../../../../docs/feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) necesită dovada latentității inițiale a întreprinderilor-răspuns și a misiunii consumatorului de a solicita cererea.
