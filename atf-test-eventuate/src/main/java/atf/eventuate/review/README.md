# Revizuirea dovezilor Eventuate capturate

## Pe scurt

Acest pachet conține dovezi originale. Apelantul furnizează așteptări de caz independente; revizuirea nu invocă un organism de testare, trimite o cerere HTTP sau interoghează o bază de date.

| Limite | Responsabil |
|---|---|
| [CapturedEvidenceReview](CapturedEvidenceReview.java) | Admiterea inițială a fișierelor, verificarea hash și acordul nativ/profil |
| Alegerea cauzei/profilului nativ | [Adaptor de încercare](../../../../../../../atf-test-eventuate/src/test/java/atf/eventuate/tests/support/review/NativeReviewCommand.java) |
| Graficul și protocolul punctului de control | [Pilot local](../../../../../../../atf-tests/src/test/review/README.md) |

## O cursă capturată, fapte separate

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8}}}%%
flowchart LR
    subgraph Boundary["Pachet capturat"]
        direction TB
    Original["Original HTML și XML"] -->|verifică octeți exacti| Identity["Identitatea capturată"]
    Case["Profilul de caz independent"] -->|definește populația preconizată| Check["Verificarea nativă și a artefactelor"]
    Identity -->|Provizii observate| Check
    Check -->|acord sau refuz reglementat| Result["Rezultatul revizuirii"]
    end
```

<details>
<summary><strong>Legendă — Rezultatul captat și verdictul de revizuire</strong></summary>

- Numele pachetelor conțin fișiere regulate cu căi locale normalizate și valori exacte SHA-256 . Se refuză duplicate/trailare JSON, căi de evacuare și hașișuri neuniform.
- Original JUnit clasă / identitatea metodei, cazurile omise și numărul de eșecuri sunt verificate independent de HTML. Profilul de raportare de stare validează scenariile și populația de comparație preconizată.
- O invocare care nu a fost intenționată rămâne un eșec nativ chiar și atunci când este acceptat contractul negativ capturat. Domeniul de aplicare este CAPTURED_EVIDENCE_ONLY, mai degrabă decât o nouă aplicație PASS.

</details>

<details>
<summary><strong>Referințe — punerea în aplicare și porturile publice</strong></summary>

- [Controalele fișierului original și ale XML](CapturedEvidenceReview.java)
- [Contract de raportare privind profilul public](../../../../../../../lib/README.Reporting.md)
- [Punctul de control și revizuirea operatorului](../../../../../../../docs/governance/ATF_Evidence_Review.md)

</details>

## Controalele de admitere

| Intrare | Dovezi admise |
|---|---|
| bundle.json | Până la 64 KiB. Caz așteptat, randator și sondă, cu nume de artefact relative și hași. |
| Original XML | Până la 8 MiB pe fișier. Identitățile de caz selectate exact și rezultatele declarate. Skings, eșecuri neașteptate, DTDs și rezoluția externă a entității sunt refuzate. |
| Original HTML | Până la 64 MiB. Trebuie să se potrivească cu profilul artefactului deținut de caz și hașiș înregistrat. |
| Selecție | API, convergenta, mesaj si suita MOCK . SQL si LIVE folosesc propriile trasee de acceptare. |

CLI întoarce BLOCKED pentru intrare refuzat. Graficul păstrează refuzul nativ distinct de punctul de control și erorile de fișier rezultat. Artefactele originale păstrează rezultatele lor native.

[Strategia canonică](../../../../../../../docs/ATF_TestingStrategy.md) deține distincția dintre elementele probate, dovada infrastructurii și acceptarea efectivă a aplicațiilor.
