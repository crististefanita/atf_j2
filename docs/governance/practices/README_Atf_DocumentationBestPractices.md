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

- Traduceți textul și etichetele diagramelor. Păstrați exact denumirile API, codul, datele de test literale și fișele de proveniență.

- Păstrați căile relative, ancorele, codul, comenzile și topologia. Rulați verificarea după înregistrarea ambelor commituri.

<details>
<summary><strong>Verificați ambele ediții ale filialei</strong></summary>

~~~powershell
node config/verify-documentation-editions.mjs main main_RO
~~~

</details>

## Diagrame și tabele

- O diagramă răspunde unei întrebări și identifică dacă marginile înseamnă fluxul de date, ciclul de viață sau dependențele.
- Etichetați fiecare margine cu relația sa; utilizați noduri scurte și setări de sirenă nativă lizibile.
- Plasați o legendă colapsabilă imediat după diagramă, urmată de referințe sursă.
- Păstrați fiecare glonț legendar în două propoziții și 50 cuvinte vizibile. Păstrați rapid-scan paragrafe în termen de trei propoziții.
- Utilizați tabele pentru cartografieri cu adevărat paralele. Separați diferitele responsabilități sau probe.
- O diagramă nu poate înlocui sursa reală, dovezile privind timpul de funcționare sau așteptările verificate independent.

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
