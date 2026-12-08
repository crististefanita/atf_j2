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

<details>
<summary>GOV-006 — identitatea completă a primirii</summary>

```text
Library coordinate: atf.api:atf-governance-kit:1.0.0-g2
Receipt SHA-256: 222f20f65a39a2a6b1eeeb98169f18d4599b59e8e1ea8e793dfead764b9c10ca
```

</details>

<details>
<summary>Identitate — hașișuri de publicare și sigiliu sursă</summary>

```text
JAR SHA-256: 1cfe8f7ed00d95f2b7c7774777999b4352700ebd5081dc2089a7c3dfa7ffd380
POM SHA-256: 132016d169c57809219e34af18238e2319101f752e68c92140a274dd1de0f25f
Source seal: 3fccaf7e3ddd67f94bd0a7b302a476b41c40531572c0c1c31801f6c3e5c27c8a
```

</details>

## Contract verificabil

O rădăcină greșită, inventar necesar gol sau regula obligatorie neexecutată ID trebuie să oprească verificarea. Constatări păstrează codul de regulă, calea, linia, observare, cerință și indiciu de reparații.

Testele locale invocă reguli comune și păstrează elementele lor negative. Adăugați în mod explicit o regulă specifică proiectului; aceasta nu trebuie să înlocuiască norma comună prevăzută.

## Întreținere

A se vedea [contract de distribuție și acceptare](../docs/governance/ATF_Governance_Library.md) pentru proprietatea, verificarea încărcată-binară și limitele de probe. Menține modificările algoritmice și regresiile lor la producător; politicile de produs rămân locale.
