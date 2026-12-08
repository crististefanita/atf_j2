# Biblioteca de guvernanță și politica J2

## Pe scurt

Kitul de Guvernanță publicat deține documente reutilizabile și reguli Maven. Ambalajele Native J2 păstrează selecția locală, politica de proiect, intrările negative și acceptarea.

| Strat | Mecanismul partajat | Responsabilitatea locală |
|---|---|---|
| Documentație | Stil, proza, diagrame, structura, ancore si link-uri | Locații lingvistice, de inventariere și întreținute |
| Compatibilitatea cu Maven | Substituiri pentru versiuni admise exact | Proprietar calificat/tuple de dependență |
| Identitate | Identitatea arhivei încărcate | Pereche selectată, hașișuri și sigiliu sursă |
| Acceptarea | Diagnostice acționale | Verdictul nativ și acoperirea obligatorie a normelor |

## Fluxul de verificare

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Policy["Profilul J2"] -->|configurări| Kit["Kit de guvernare JAR"]
    Sources["Inventar explicit"] -->|provizii| Kit
    Kit -->|întoarce| Findings["Diagnostice"]
    Findings -->|verificat de| Native["Ambalaje native"]
```

<details>
<summary><strong>Legendă — proprietate și probe</strong></summary>

- Biblioteca deține algoritmi și vocabular de remediere.
- J2 deține inventarul, excluderea, controalele necesare și verdictele native.
- Calificarea producătorilor este menținută separat de executarea de către consumatori.

</details>

<details>
<summary><strong>Referințe — surse contractuale</strong></summary>

[Ghid publicat](../../lib/README.Governance.md) · [Selecție nativă](../../atf-tests/README.md) · [Politică](../../config/atf-governance-policy.json).

</details>

## Admiterea

- Necesită o pereche de JAR/POM fizică, coordonate declarate și hașișuri înregistrate.
- Verificați originea reală a clasei încărcate; nu satisfaceți un test binar prin încărcarea claselor de producători.
- Refuză un inventar sau ambalaj care lipsește. Numărul nativ al producătorului nu este o dovadă de execuție locală.
- Păstrați instalații de reparații și rele, inclusiv relocarea configurației și tuplele de compatibilitate exacte.

## Structura locală

Configurația de timp de execuție aparține în config; proveniența bibliotecii aparține lib. Istoria importului de surse rămâne în config/provenance cu rolul său istoric original de octet hash și explicit.

[Regulile spațiului de lucru](../execution/ATF_Workspace_Rules.md) sunt menținute sub docuri, fără copie AGENTS rădăcină. [Criterii de documentare deschise](../feedback/quality/ATF_Documentation_Feedback.md) rămâne distinct de contractele stabilite.

[Revizuirea probelor](ATF_Evidence_Review.md) separă descoperirile bibliotecii, verdictele native și pilotul local LangGraph .

## Urmăriți o regulă pentru proprietarul activ

| Întrebare de revizuire | Sursa adevărului |
|---|---|
| Care este implementarea încărcată? | [Rădăcină POM](../../pom.xml), [proveniență binară](../../lib/library-provenance.json) și [Testul de adoptare](../../atf-tests/src/test/java/atf/libraries/governance/GovernanceLibraryAdoptionTest.java) |
| Ce contează ca document reglementat? | [Descoperire și profil nativ](../../atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationGovernanceSupport.java). Acesta include pachetul READMEs și Markdown sub directoarele de documente ale modulului declarate. |
| Cine verifică că cererile se potrivesc cu J2? | [Teste de dispunere și versiune locală](../../atf-tests/src/test/java/atf/j2/governance/J2DocumentationGovernanceTest.java) și [încercări contractuale diagrame](../../atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/J2DiagramContractTest.java) |
| Unde este locul unui defect portabil de reglementare? | J2 înregistrează eșecul observat al consumatorului și verifică perechea de înlocuire selectată. |
