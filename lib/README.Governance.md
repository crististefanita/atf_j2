<a id="governance-kit"></a>
# Guvernanță Kit

## Pe scurt

Kit de guvernare oferă o implementare a documentației portabile și a controalelor sursei. Proiectul consumatoare păstrează inventarul, profilul explicit și testele JUnit care decid acceptarea.

| Responsabilitate | Responsabil | Limite |
|---|---|---|
| Algoritmi, diagnostice și regresii negative | Bibliotecă | Fără norme de aplicare |
| Module, excepții și cerințe suplimentare | Consumator | Nu există algoritmi copiați |
| JUnit Selectarea și dovada executării | Ambalaj local | Nicio descoperire implicită a testului de la un JAR |

## Integrare

- Coordonare: `atf.api:atf-governance-kit:1.0.0-g19`; Java 21, fără dependență JUnit .
- Dependența neutră `atf.api:atf-core:1.0.0-c6` furnizează analiza lexică existentă. Este separată de orice modul de bază definit de consumator.
- A se indica biblioteca în domeniul de aplicare `test` . Utilizați `compile` numai pentru adaptoarele `src/main` într-un modul de susținere a încercării; nu o expediați cu aplicația.
- Păstrează JAR/POM pereche în `lib/`Maven. `validate` instalează actual POM cu dependențele sale; nu generați un gol POM.

<a id="publication-evidence"></a>
## Dovezi de publicare

| Domeniu | Dovezi actuale |
|---|---|
| Pereche selectată | [JAR g19](atf-governance-kit-1.0.0-g19.jar) · [POM g19](atf-governance-kit-1.0.0-g19.pom) |
| Calificarea nativă a producătorului | Teste 198 ; defecțiuni/eroare 0 /scuipat |
| Acceptarea de către consumatori | Ambalaje originale, profile și oracole executa separat |

GOV-006 măsoară un profil neutru. Găsiți chitanța originală prin [sursă bibliotecă](README.md#shared-library-source) și utilizați acceptarea locală de mai sus pentru acest consumator.

Toolkitul Node separat verifică referințele proiectului. [Descriptorul local](../config/atf-documentation-tools.json) fixează arhiva, loaderul și manifestul.

## Contract verificabil

O rădăcină greșită, inventar necesar gol sau regula obligatorie neexecutată ID trebuie să oprească verificarea. Constatări păstrează codul de regulă, calea, linia, observare, cerință și indiciu de reparații.

Testele locale invocă reguli comune și păstrează elementele lor negative. Adăugați în mod explicit o regulă specifică proiectului; aceasta nu trebuie să înlocuiască norma comună prevăzută.

## Întreținere

A se vedea [contract de distribuție și acceptare](../docs/governance/ATF_Governance_Library.md) pentru proprietatea, verificarea încărcată-binară și limitele de probe. Menține modificările algoritmice și regresiile lor la producător; politicile de produs rămân locale.
