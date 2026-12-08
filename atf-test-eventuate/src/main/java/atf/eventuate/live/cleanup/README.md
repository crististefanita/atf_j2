# Curățarea datelor cazului Eventuate

## Pe scurt

Curățarea este o operație delimitată peste identități exacte deținute de invocare. Nu poate reda POST, șterge o populație la nivelul clientului sau modifica verdictul original al testului.

| Intrare | Responsabilitate |
|---|---|
| [OwnedData](OwnedData.java) | Marcator unic, starea de expediere/acunoaștere și instantaneu de proprietate imuabil |
| [CleanupSnapshot](CleanupSnapshot.java) | CLEAN, NOT_REQUIRED, UNCERTAIN sau FAILED, conte angajat și proprietate deținută |
| [JdbcOwnedCleanup](JdbcOwnedCleanup.java) | Ștergere exactă a limitelor, răsturnare și o citire separată a datelor |
| [OriginalCleanupEvidence](OriginalCleanupEvidence.java) | Admite o rulare individuală reală eșuată folosind XML-ul original, sursă/profil și HTML nemodificat |
| [OwnedDataReconciliation](OwnedDataReconciliation.java) | Corelație explicită mai târziu, urmată de curățare cu scop limitat numai atunci când este sigur |
| [ReconcileOwnedDataCommand](ReconcileOwnedDataCommand.java) | Chitanța de curățare privată separată; FAIL original rămâne neschimbat |

## Dispoziție sigură

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8}}}%%
flowchart LR
    subgraph Boundary["Deținută de curățare"]
        direction TB
        Ledger["Identitatea deținută capturată"] -->|efecte terminale recunoscute| Delete["Ștergere tranzacțiilor în domeniul de aplicare"]
        Ledger -->|rezultatul încă în zbor| Uncertain["UNCERTAIN, păstrează datele"]
        Delete -->|comite o altă conexiune| Readback["Dovada absenței independente"]
        Uncertain -->|observație explicită ulterioară, fără POST| Reconcile["Reconciliere între original și eșec"]
        Reconcile -->|proprietate exactă terminal stabilit| Delete
    end
```

<details>
<summary><strong>Legendă — Curățare și incertitudine</strong></summary>

- O confirmare și efecte terminale capturate permit curățenia exactă. Un POST temporizat poate încă comite mai târziu; absența în acel moment nu este curățare de succes.
- Markerul și IDs supraviețuiesc în primirea privată, inclusiv eșec. Markeri străini, populații ambigue și date de referință nelegate previn ștergerea.
- Reconcilierea explicită mai târziu consumă o limită de citire existentă separată. Rezultatul său completează FAIL originar și nu poate deveni aplicație PASS.

</details>

<details>
<summary><strong>Referințe — operațiuni și verificări</strong></summary>

- [Contracte de curățare](../../../../../../test/java/atf/eventuate/tests/unit/live/cleanup/OwnedCleanupContractTest.java)
- [Configurare explicită/reconciliere](../../../../../../../../atf-setup/README_Eventuate.md)
- [Limitele de publicare](../../../../../../../../docs/reporting/ATF_Publication_Gate.md)

</details>

## Citiți starea de curățare

| Stare | Cum să-l interpreteze |
|---|---|
| NOT_REQUIRED | Nu a fost încercată nicio mutație de afaceri. |
| CLEAN | Readback-ul angajat a găsit zero comenzi rămase, clienți și rezerve în domeniul de aplicare. |
| UNCERTAIN | Dispeceratul, identitatea sau starea terminală rămân ambigue. Păstrarea datelor și a alerga original pentru reconciliere explicită. |
| FAILED | Curățarea sau recidiva comisă nu a reușit. Păstrați eșecul său alături de rezultatul execuției originale. |
