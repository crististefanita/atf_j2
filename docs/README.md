# Documentația ATF J2

## Pe scurt

Consultați sursa, configurația și perechile de biblioteci publicate pentru a înțelege sistemul actual. Dovezile originale arată ce a demonstrat o anumită execuție.

~~~mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Question["Întrebarea cititorului"] -->|identifică responsabilul| Architecture["Arhitectură și execuție"]
    Question -->|verifică rezultatele| Evidence["Testare și raportare"]
    Question -->|analizează dovezile capturate| Review["LangGraph și verificare nativă"]
~~~

<details>
<summary><strong>Legendă — trasee de lectură</strong></summary>

- Săgețile leagă fiecare întrebare de ghidul potrivit.
- Verificarea LangGraph analizează dovezi MOCK capturate. JUnit și Surefire stabilesc rezultatul nativ.

</details>

<details>
<summary><strong>Referințe — ghidurile de bază</strong></summary>

- [Contractul de arhitectură](architecture/ATF_Architecture.md)
- [Contractele de testare](testing/README.md)
- [Contractul de revizuire a dovezilor](governance/ATF_Evidence_Review.md)

</details>

| Responsabilitate | Punct de intrare |
|---|---|
| Limitele modulelor și compoziția aplicației | [Arhitectură](architecture/ATF_Architecture.md) · [Domeniu](architecture/ATF_J2_Scope.md) · [Consumatorul Core](architecture/ATF_Core_Consumer.md) |
| Build-uri izolate, configurare și administrarea laboratorului | [Execuție](execution/README.md) · [Reguli de lucru](execution/ATF_Workspace_Rules.md) · [Configurare](execution/ATF_Setup_Contract.md) |
| Mecanisme comune și politica nativă J2 | [Guvernanță](governance/README.md) · [Adoptarea bibliotecii](governance/ATF_Governance_Library.md) |
| Convenții pentru documentație, cod și revizuire | [Practici](governance/practices/README.md) |
| Dovezi, porturi de raportare și inspecție | [Raportare](reporting/ATF_Reporting_Contract.md) · [Condiții de publicare](reporting/ATF_Publication_Gate.md) |
| Selecții native și limite de acceptare | [Strategie](ATF_TestingStrategy.md) · [Comenzi de testare](testing/ATF_Testing_Guide.md) · [Selecții Eventuate](testing/ATF_Eventuate_Testing.md) |
| Criterii deschise de îmbunătățire și responsabilii lor | [Feedback](feedback/README.md) |

## Alegeți o cale de revizuire

| Am nevoie să | Încep cu | Confirm cu |
|---|---|---|
| Verific o schimbare locală | [Ghidul de testare](testing/ATF_Testing_Guide.md) | [Strategia și limitele dovezilor](ATF_TestingStrategy.md) |
| Urmăresc o comandă LIVE prin servicii | [Integrarea LIVE](testing/ATF_Eventuate_Integration.md) | [Selecțiile native](testing/ATF_Eventuate_Testing.md) |
| Auditez sau public un raport original | [Contractul de raportare](reporting/ATF_Reporting_Contract.md) | [Calificarea dovezilor din aceeași execuție](reporting/ATF_Publication_Gate.md) |
| Aflu ce a demonstrat o execuție anterioară | [Catalogul dovezilor](testing/ATF_Evidence_Catalog.md) | Fișa originală și domeniul acelei execuții |
| Reiau analiza unor dovezi MOCK capturate | [Revizuirea dovezilor și LangGraph](governance/ATF_Evidence_Review.md#local-langgraph-review-boundary) | [Comenzile pilotului](../atf-tests/src/test/review/README.md) |

## Edițiile pe branch-uri

Branch-ul `main` conține ediția engleză. Branch-ul `main_RO` conține ediția română la aceleași căi. Revizuiți orice schimbare în ambele ediții dacă afectează textul, etichetele diagramelor sau ordinea de lectură.

## Locații întreținute

- [Regulile spațiului de lucru](execution/ATF_Workspace_Rules.md) se păstrează în directorul execution. Această locație înlocuiește copia AGENTS de la rădăcină.
- [Proveniența bibliotecilor](../lib/library-provenance.json) se păstrează lângă perechile publicate.
- [Istoricul importurilor](../config/provenance/README.md) păstrează identitatea octeților originali separat de responsabilitatea pentru sursa curentă.
- README-urile pachetelor descriu responsabilitățile locale, iar ghidurile proiectului trimit către inventare și jurnale acolo unde acestea sunt administrate.
