# Calificarea dovezilor Eventuate pentru publicare

## Pe scurt

O execuție calificată leagă XML-ul original Surefire, faptele capturate și HTML-ul Extent sau alternativ de o singură identitate stabilită înainte de lansare. Controlul aparține consumatorului J2 și inspectează rezultatele deja produse de aplicație și de biblioteca Reporting selectată.

## Sursele dovezilor

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8}}}%%
flowchart LR
    subgraph Boundary["O singură selecție nativă"]
        direction TB
        Identity["UUID, sursă și profil"] -->|stabilește identitatea înainte de lansare| Native["XML original Surefire"]
        Identity -->|leagă aceeași invocare| Facts["Fapte capturate, păstrate privat"]
        Facts -->|generează și închide| HTML["HTML original Extent sau alternativ"]
        Native -->|furnizează cazurile și rezultatele exacte| Gate["Calificare numai în citire"]
        HTML -->|se verifică după profilul independent| Gate
        Facts -->|confirmă corelarea independentă în aplicație| Gate
        Gate -->|acceptă numai READY| Public["Copiere permisă și verificarea copiei"]
    end
```

<details>
<summary><strong>Legendă — identitate și publicare</strong></summary>

- Identitatea include revizia Git reală, amprenta octeților sursă, selecția exactă, motorul de randare și profilul de execuție. Amprenta include modificările locale pe care revizia singură nu le identifică.
- Rezultatul nativ, auditul raportului, acceptarea aplicației și publicarea au verdicte separate. Un eșec controlat își păstrează verdictul nativ și la acceptarea aplicației.
- Livrarea verifică amprentele înainte de copiere și verifică exemplarul rezultat. Acest control califică publicarea locală, iar încărcarea în GitHub se urmărește separat.

</details>

<details>
<summary><strong>Referințe — implementare și contracte</strong></summary>

- [Controlul consumatorului](../../atf-test-eventuate/src/main/java/atf/eventuate/publication/README.md)
- [Comanda nativă și așteptările independente](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/support/publication/EventuatePublicationCommand.java)
- [Contracte de componentă](../../atf-test-eventuate/src/test/java/atf/eventuate/tests/unit/publication/PublicationGateContractTest.java)
- [Responsabilitățile Reporting](ATF_Reporting_Consumer.md)

</details>

## Intrările private ale execuției

| Fișier | Semnificație |
|---|---|
| run.json | Identitatea fixată înainte de lansarea selecției native |
| source-inputs.json și profile.json | Inventarul sursei legat prin hash de octeți și profilul selectat fără secrete |
| execution.json și maven.log | Rezultatul real al procesului, confirmarea stabilității sursei și hash-ul jurnalului original |
| native/TEST-*.xml | Cazurile exacte selectate, în XML-ul original |
| reports/*.html | Ieșirea originală a motorului de randare, cu eticheta publică a execuției |
| reports/*.html.run.json | Faptele private ale invocării și hash-ul HTML-ului original după scriere |
| publication-gate.json | Verdicte distincte pentru execuția nativă, raport, aplicație și publicare |

Scripturile de calificare cer un director extern de ieșire nou și un checkout dedicat în TMP. Scriptul la distanță rulează Surefire în rețeaua verificată a aplicației, pe un runtime compilat și sigilat. Motorul laboratorului se administrează separat.

[Review-EventuateSelection](../../atf-setup/Review-EventuateSelection.ps1) citește o selecție la distanță deja încheiată. Furnizați Selection, RuntimeDirectory și OriginalRunDirectory. Omiteți PublicDirectory pentru calificare fără copiere sau indicați o destinație nouă pentru o copie calificată.

## Interpretarea verdictelor

| Decizie | Condiții de acceptare | Condiții de refuz |
|---|---|---|
| Rezultat nativ | XML original, cazurile exacte selectate și proces terminat cu succes | XML sau cazuri lipsă ori duplicate, cazuri omise, totaluri contradictorii, proces eșuat sau identitate de execuție diferită |
| Auditul raportului | HTML-ul original trece verificarea față de profilul independent care definește comparațiile așteptate. | HTML lipsă sau comparații obligatorii absente |
| Aplicație | Profil LIVE pregătit, număr real de cereri HTTP trimise, evenimente Kafka corelate, SQL independent și curățarea datelor proprii confirmată după commit | Dovezi sintetice, execuție eșuată ori observații lipsă. O execuție nepregătită cu zero cereri POST primește NOT_RUN. |
| Publicare | Deciziile obligatorii trec. HTML-ul, fișierul însoțitor și rezultatele native au aceeași identitate și corespund hash-urilor. | Dovadă eșuată, etichetă greșită, fișier însoțitor lipsă, octeți modificați sau HTML public cu căi, adrese ori credențiale private |

Un raport de eșec conform poate trece inspecția artefactelor, cu rezultatul nativ FAIL și publicarea BLOCKED. La refuzul publicării, păstrați originalele în dosarul privat.

## Dosarul public și inspecția vizuală

[PublicDossier](../../atf-test-eventuate/src/main/java/atf/eventuate/publication/PublicDossier.java) copiază doar report.html și receipt.json. Fișa publică expune identitățile necesare, contoarele, verdictele și hash-urile rezultatelor native și ale HTML-ului. Proprietățile complete Surefire și căile JVM sau de mediu rămân private.

- Inspectați secțiunile pliabile, coloanele, ultimele rânduri, derularea, tastatura și navigarea între cazuri în ambele motoare de randare.
- Consemnați cohorta calificată și domeniul inspecției în [catalogul dovezilor](../testing/ATF_Evidence_Catalog.md). Păstrați dosarul original al execuției în spațiul extern.

<a id="validated-cohort"></a>

## Cohorta validată

Cohorta Eventuate rulată pe laboratorul pregătit la 2026-12-07 a calificat opt perechi de HTML original și fișă. Fiecare dintre cele trei scenarii ale aplicației a trecut separat și în suită, cu ambele motoare de randare.

- Ambele rapoarte ale suitei au afișat toate cele 96 de comparații la 840 și 1440 de pixeli. Ultimele rânduri au fost accesibile, iar Enter a comutat detaliile aserțiunii focalizate.
- Probele independente de refuz au acoperit rezultate native lipsă sau neconcordante, HTML provenit din altă execuție, comparații absente, metadate private și aserțiuni despre aplicație bazate pe date sintetice.
- Timeout-ul original și eșecurile controlate păstrează rezultatul nativ FAIL și dovezile private. [Feedbackul pentru runtime](../feedback/runtime/ATF_Eventuate_Feedback.md#evt-local-01) urmărește pornirea la rece.
- Endpointul Orders indisponibil a produs zero cereri POST de business în toate cele șase invocări ale suitei. Șase eșecuri deliberate după capturarea efectelor finale din SQL și Kafka au păstrat excepția originală și au confirmat curățarea după commit.

[Catalogul dovezilor](../testing/ATF_Evidence_Catalog.md) descrie indexul extern al cohortei și regulile de păstrare. Amprenta sursei identifică intrarea executată. Profilul de verificare corectat a inspectat aceleași artefacte originale, fără reluarea execuției.
