# Catalogul dovezilor Eventuate

## Pe scurt

Un grup de probe a identificat independent selecții native împotriva aceleiași surse. Păstrați un indice portabil de rapoarte originale calificate și păstrați dosarul complet de execuție într-un spațiu de lucru extern.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Run["Selecție nativă · rulați UUID"] -->|păstrează| Private["Dosarul de execuție externă"]
    Private -->|furaje| Gate["Calificarea în același regim"]
    Private -->|susține| Review["Revizuire browser"]
    Gate -->|se califică| Catalog["Indicele de cohortă acceptat"]
    Review -->|înregistrări| Catalog
    Catalog -->|indici| Pair["Original HTML și primire publică"]
```

<details>
<summary><strong>Legendă — calificare și reținere</strong></summary>

- Cohorta identifică revizia testată, sigiliul octet, selecția și randorul. Fiecare execuție are propriul UUID.
- Dosarul privat păstrează original Surefire XML, jurnalele de proces, faptele brute, manifestele, capturi de viewport și note de revizuire.
- Fiecare pereche publică utilizează căi relative. Deschiderea unui raport reținut stabilește dovezi istorice pentru această cursă.

</details>

| Înregistrare | Conținut | Admiterea |
|---|---|---|
| Cohortă de aplicare | Aprobarea, credit insuficient, client necunoscut și suita în Extent și de rezervă | Testele native calificate, efectele reale de aplicare corelate și suprafețele de raportare inspectate |
| Negative controlate | Selecții, numărări de expediere, cauză și rezultat de curățare | Dovada privata de refuz sau curatare |
| Regresiuni componente | Cazuri de fixare și mutații de artefact | Domeniul de aplicare și proveniența separate |
| Pereche publică | report.html și receipt.json per selecție și randator | Poarta acceptată, copie octet-identică verificată |

Păstrați ultimul index cohorta acceptat alături de perechile sale publice. Înregistrați revizia testată, sigiliul sursă, domeniul de aplicare de revizuire și selecție exactă pentru fiecare link.

- Menținerea eșecurilor inițiale în dosarul privat și explica impactul lor de acceptare în feedback.
- Păstrați un lot incomplet în statutul de candidat.

[Poarta de publicare](../reporting/ATF_Publication_Gate.md) · [Selecții native](ATF_Eventuate_Testing.md) · [Acceptarea cererii](../feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01)
