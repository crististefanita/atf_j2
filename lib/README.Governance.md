<a id="governance-kit"></a>
# Governance Kit — reguli comune, politici locale

## Pe scurt

Governance Kit oferă reguli reutilizabile pentru documentație și cod sursă. J2 stabilește inventarul și profilul local și decide acceptarea prin teste JUnit.

| Responsabilitate | Responsabil | Domeniu |
|---|---|---|
| Algoritmi, diagnostice și probe negative | Bibliotecă | Reguli reutilizabile |
| Module, excepții și cerințe suplimentare | Consumator | Politica proiectului |
| Selecția JUnit și dovada executării | Adaptor local | Suitele declarate de J2 |

## Integrare

- Coordonata `atf.api:atf-governance-kit:1.0.0-g20` necesită Java 21. JUnit aparține suitelor consumatorului.
- Dependența neutră `atf.api:atf-core:1.0.0-c6` furnizează analiza lexicală. Modulele Core ale consumatorului își păstrează propriul rol.
- Declară biblioteca în scope `test`. Folosește `compile` pentru adaptoarele din `src/main` ale unui modul de suport al testelor.
- Păstrează perechea JAR/POM în `lib/`. Faza Maven `validate` instalează POM-ul original cu dependențele sale.

<a id="publication-evidence"></a>
## Dovezi de publicare

| Domeniu | Dovadă |
|---|---|
| Perechea selectată | [JAR g20](atf-governance-kit-1.0.0-g20.jar) · [POM g20](atf-governance-kit-1.0.0-g20.pom) |
| Calificarea producătorului | [Proveniența pachetului](library-provenance.json) atestă sursa și rezultatul nativ |
| Acceptarea locală | J2 rulează adaptoarele, profilul și verificările sale |

Mecanismele comune se află în [sursa bibliotecii](README.md#shared-library-source). J2 verifică pachetul încărcat și profilul propriu.

Toolkitul Node verifică referințele între proiecte. [Descriptorul local](../config/atf-documentation-tools.json) fixează arhiva, loaderul și manifestul.

## Contract verificabil

O rădăcină greșită, un inventar obligatoriu gol sau o regulă obligatorie neexecutată opresc verificarea. Diagnosticul indică regula, calea, linia, observația, cerința și remedierea.

Testele locale rulează regulile comune și păstrează probele negative. Declară regulile specifice proiectului în profilul J2 și rulează întregul set obligatoriu.

## Întreținere

[Contractul de distribuție și acceptare](../docs/governance/ATF_Governance_Library.md) descrie responsabilitățile, verificarea pachetului încărcat și limitele dovezii. Producătorul menține algoritmii și regresiile lor, iar J2 menține politica produsului.
