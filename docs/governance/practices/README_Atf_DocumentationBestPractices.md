# Practici de documentare ATF

## Pe scurt

Un README este un contract navigabil. Primul său ecran explică scopul, proprietatea, fluxul principal, verificarea și următorul document al proprietarului.

| Întrebare | Conținutul necesar |
|---|---|
| Ce-i asta? | Scop și rezultat produs |
| Cine e proprietarul? | Responsabilitatea și limitele dependenței |
| Cum curge? | O scurtă diagramă, tabel sau listă schematică |
| Cum se verifică? | Criteriul de selecție nativă sau de acceptare observabilă |
| Unde e detaliul? | Linkuri reale către proprietari și ghiduri normative |

## Stilul casei

- Utilizați un H1, secțiuni comandate, subsecțiuni progresive și gloanțe de bord.
- Utilizați Markdown semantic; evita fonturi pagină, stiluri inline și prezentare HTML.
- Păstrați proza normală scurt; detalii de utilizare pentru rațiune lungă, exemple și tabele secundare.
- Tastați fiecare gard și păstrați comenzile, identificatorii și octeții artefact publicați exact.
- Mențineți fiecare grup de navigație documentat, inclusiv indexul său, în cadrul a opt intrări imediate.

## Limba

[Politica branch-ului](../../../config/atf-governance-policy.json) declară limba ediției. Branch-ul `main` folosește engleza. Branch-ul `main_RO` folosește româna.

- Traduceți textul și etichetele diagramelor. Păstrați exact denumirile API, codul, datele de test literale și fișele de proveniență. Păstrați octeții originali ai dovezilor când traduceți ghidul care le însoțește.

- Păstrați căile relative, ancorele, codul, comenzile și topologia. Rulați verificarea după înregistrarea ambelor commituri.

<details>
<summary><strong>Verificați ambele ediții</strong></summary>

~~~powershell
node config/verify-documentation-editions.mjs main main_RO
~~~

</details>

## Diagrame și tabele

- Formulați câte o întrebare pentru fiecare diagramă și dați-i un titlu care se înțelege de sine stătător.
- Folosiți etichete scurte pentru noduri și câte un verb pentru fiecare relație. Legenda explică ce trece de-a lungul săgeților și cine răspunde de limita respectivă.
- Așezați o singură legendă extensibilă imediat sub diagramă, urmată de referințe către responsabilul sursei și către verificare.
- Limitați fiecare punct din legendă la două propoziții și 50 de cuvinte vizibile. Păstrați paragrafele menite lecturii rapide la cel mult trei propoziții.
- Folosiți tabele pentru comparații între elemente echivalente și delimitați responsabilitatea, execuția și dovezile.

<a id="diagram-orientation"></a>

### Alegerea direcției de citire

| Întrebare | Formă preferată |
|---|---|
| Ce module colaborează sau cum circulă dovezile? | `flowchart LR` cu un traseu principal și ramuri locale scurte |
| În ce ordine interacționează participanții? | `sequenceDiagram` cu participanții esențiali |
| Ce stări și tranziții sunt posibile? | `stateDiagram-v2` pentru stările și condițiile de care are nevoie cititorul |
| Ce tipuri stabile formează interfața? | `classDiagram` pentru porturile și modelele publice |

Guvernanța Markdown din J2 cere în prezent `flowchart LR` la nivelul principal. Comparați-l cu o variantă `TB` când întrebarea privește niveluri sau limite de responsabilitate. Un `direction TB` local, într-o diagramă `LR`, poate păstra lizibil un grup compact.

- Alegeți o dispunere verticală pentru un grup doar dacă acesta reprezintă niveluri sau limite și astfel se urmăresc mai ușor intersecțiile, lungimea traseelor sau împărțirea etichetelor pe rânduri.
- Păstrați fiecare nivel compact. Explicați în legendă relațiile dintre niveluri și cine răspunde de trecerea dintre ele.
- Comparați ambele ediții randate la lățimea de lectură vizată. Verificați etichetele, intersecțiile și poziția legendei, deoarece textul românesc poate cere mai mult spațiu.
- Păstrați orientarea aprobată când răspunde deja întrebării. Verificați după schimbarea dispunerii că fiecare săgeată corespunde în continuare sursei.

Practicile de documentare din J0 (`docs/practices/README_Atf_DocumentationBestPractices.md`) descriu excepția. [Guvernanța diagramelor din J2](../../../atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationDiagramGovernanceTest.java) verifică forma sursei, etichetele relațiilor și legenda alăturată.

## Locații și proprietate

| Informații | Responsabil |
|---|---|
| Intrarea în proiect | Indexul rădăcinii README și al docurilor |
| Contract stabil | Modulul/pachetul relevant sau ghidul tematic al proprietarului |
| Configurări timp de execuție | config/ |
| Perechi și proveniență publicate | lib/ lib/ |
| Norme de muncă | docs/execution/ATF_Workspace_Rules.md |
| Rulează jurnale, capturi de ecran și publică notele de verificare | Dosarul cu dovezi externe deținut |

## Alege documentul de către proprietarul său

| Întrebarea cititorului | Pune răspunsul aici. |
|---|---|
| Ce componentă sau suită ar trebui să rulez? | Modulul README cu punctele sale de intrare și limitele probelor. |
| De ce a acceptat sau a refuzat acest pachet o observație? | Pachetul README lângă codul de detinere. Link prima implementare și testul nativ care respectă limita. |
| Cum cooperează mai multe module sau instrumente? | Ghid tematic de proiect. Păstrați cartografieri detaliate cu proprietarii lor și le conectați din ghid. |
| Ce recupereaza pilotul local LangGraph sau recunoaste? | Revizuirea runbook lângă codul pilot, cu politica de context selectată și link-uri către grafic și verificatorul nativ. |

Utilizați [Atlas LIVE](../../../atf-test-eventuate/src/main/java/atf/eventuate/live/README.md) ca exemplu J2. Un modul leagă proprietarul; un ghid de pachet explică o responsabilitate, limita de eșec și dovada de pornire.

## Întreținerea Feedback

- Menținerea doar a unui decalaj nerezolvat, proprietar, criteriu de închidere a impactului și falsificativ.
- Eliminați textul TODO rezolvat după ce contractul său și regresie sunt descoperite la proprietar.
- Nu transforma feedback-ul într-un jurnal rezultat sau copiați backlog un alt proiect.
- Păstrați dovezi istorice originale și distingeți-le de acceptarea curentă a sursei.

<a id="review"></a>

## Revizuire

| Permisul de revizuire | Dovezi |
|---|---|
| Fidelitate și proprietate | Comparați afirmația cu sursa live, POM eficace și așteptările independente în teste. |
| Navigare și lizibilitate | Urmați link-uri relative și ancore stabile. Inspectați primul ecran și a făcut diagrama, apoi deschide legenda sa. |
| Verificarea | Rulați [porți native](../../../atf-tests/README.md#choose-the-gate-by-change) în TMP și rețineți ieșirea originală. |

Calificarea scorului, proprietatea, navigarea, lizibilitatea și verificabilitatea pe puncte 20 fiecare. Deduceri la sol în lacunele observate și să păstreze rezultatul cu dovezile de revizuire.
