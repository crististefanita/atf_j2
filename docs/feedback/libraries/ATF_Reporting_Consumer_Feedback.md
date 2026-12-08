# Raportarea

## Pe scurt

J2 deține Adaptoare Eventuate/SQL , așteptări și acceptare artefact. J0 deține Raportare APIs, Implementări Extent/retragere și componente de raport nativ. Utilizați [pereche fizică selectată](../../../lib/README.Reporting.md) și [manifest](../../../lib/library-provenance.json), mai degrabă decât o sursă de checkout, pentru a decide adoptarea.

<a id="report-sql-steps-116"></a>

## REPORT-SQL-STEPS-116

**Owner: J0 producator, apoi J2 adoptarea consumatorului.** Tipat JDBC captură există în J2. perechea de raportare selectată nu expune încă nativul solicitat SQL pas APIObservațiile generice sunt proiecția actuală, mai degrabă decât o completare SQL Redator.

- Adăugați intrări neutre imutabile SQL și porturi publice pentru interogare, legături tiptate comandate, metadate comandate/reverse, execuție ID, durată, rezultat și clasificarea eșecului original. Nu depind de executarea JDBC/SQL , schema H2 sau aplicație.
- Render o expandabilă SQL pas în ambele Extent / Fallback, cu interogare distinct, parametri și secțiuni rezultate. Păstrați etichete duplicate, SQL NULL versus textul nul/gol, DECIMAL și rezultatele eșuate/incomplete.
- Configurați separat bugetele HTML : implicitele propuse sunt interogarea caracterelor 4,096 , leagă 2,048, rezultatele 16,384 și agregatele 1,048,576. Acestea sunt propuneri de acceptare, nu sunt disponibile taste de configurare. Validarea valorilor invalide/extreme și definirea unităților exacte.
- Redactați înainte de previzualizare; rețineți numărul omisiunii, dimensiunile originale și completitudinea. Niciodată nu împărțiți un punct de cod Unicode, expuneți legăturile sensibile sau deduceți rezultatul egalității de text scurtat. Previzualizare Assertions rămâne 240, independent de bugetele SQL .
- Adăugați cazuri de componente Native Reporting pentru conținut gol, larg, lung, multiline și ostil, etichete duplicate, NULL/tipuri, rânduri mari și eșec simultan de execuție/publicare. Includeți mutațiile deliberate de date/geometrie și inspecția îngustă/normală a fiecărui coloană și ultimul rând.

**Closure:** J0 oferă un JARcalificat /POM și SQL nativ QZXXZQ API/componente; J2 îl adoptă fără reluarea SELECT , furci de rand sau verdicte reevaluate. Aceeași identitate capturată apare atât în randers cu omisiune veridică configurabilă și expansiune inspectată / aspect de coloană.

## REPORT-FALLBACK-RESULT-WIDTH-101

**Owner: Geometrie J0; adopție J2.** Păstrați insigna de avertizare se potrivesc distinct de fidelitatea datelor. Insigna de măsură, celula și ambalajul la lățimi normale și înguste, cu un mutant geometric independent care nu reușește. O afirmație text-doar sau un alt tabel care caută corect nu poate închide acest criteriu.

## Contracte consolidate

Profile de caz explicite, semantica temporala curenta si comparatie completa inainte de previzualizare sunt stabile [contracte de consum](../../testing/ATF_Eventuate_Testing.md). Nu redeschide propunerile de adoptie/simulare vechi ca lipsesc APIs. Fiecare cerere noua are nevoie de coordonate selectate, intrare minima, asteptate / observata artefacte si o cerere de componenta de producator nativ.
