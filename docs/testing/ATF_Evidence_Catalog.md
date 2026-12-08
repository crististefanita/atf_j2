# Catalogul dovezilor Eventuate

## Pe scurt

O cohortă reunește selecții native identificate independent, executate pe aceeași sursă. Păstrați un index portabil al rapoartelor originale calificate și dosarul complet al execuției într-un spațiu de lucru extern.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":18,"rankSpacing":16,"padding":7}}}%%
flowchart LR
    Run["Rulare"] -->|produce| Private["Dosar"]
    Private -->|alimentează| Gate["Calificare"]
    Private -->|susține| Review["Inspecție"]
    Gate -->|admite| Catalog["Index"]
    Review -->|documentează| Catalog
    Catalog -->|indică| Pair["Pereche publică"]
```

<details>
<summary><strong>Legendă — calificarea și păstrarea dovezilor</strong></summary>

- Cohorta identifică revizia testată, amprenta octeților sursă, selecția și motorul de randare. Fiecare execuție are propriul UUID.
- Dosarul privat păstrează XML-ul Surefire original, jurnalele procesului, faptele brute, manifestele, capturile din browser și notele de inspecție.
- Calificarea și inspecția în browser fundamentează indexul. Perechea publică folosește căi relative, iar raportul original este dovadă istorică pentru rularea respectivă.

</details>

| Înregistrare | Conținut | Criteriu de includere |
|---|---|---|
| Cohorta aplicației | Aprobare, credit insuficient, client necunoscut și întreaga suită în Extent și în motorul alternativ | Teste native calificate, efecte reale corelate în aplicație și suprafețe de raport inspectate |
| Probe negative controlate | Selecțiile exacte care au eșuat, numărul de trimiteri, cauza originală și rezultatul curățării | Dovezi private ale refuzului sau curățării |
| Regresii de componentă | Cazuri cu date de test și mutații ale artefactelor | Domeniu și proveniență distincte |
| Pereche publică | report.html și receipt.json pentru fiecare selecție și motor de randare | Calificare acceptată și copie verificată octet cu octet |

Păstrați ultimul index acceptat al cohortei lângă perechile sale publice. Pentru fiecare legătură, consemnați revizia testată, amprenta sursei, aria inspecției și selecția exactă.

- Păstrați eșecurile originale în dosarul privat și explicați în feedback efectul lor asupra acceptării.
- Păstrați un lot incomplet în statutul de candidat.

[Condiții de publicare](../reporting/ATF_Publication_Gate.md) · [Selecții native](ATF_Eventuate_Testing.md) · [Acceptarea aplicației](../feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01)
