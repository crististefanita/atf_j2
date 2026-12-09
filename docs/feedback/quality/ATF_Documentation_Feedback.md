# Documentare

## Pe scurt

Proprietatea actuală, navigarea tematică, stilul englezesc, configurarea/revendicarea/revendicarea și versiunea/modulul faptele sunt contracte executabile de consum. Regulile de Markdown partajate sunt gestionate prin intermediul Kitului de Guvernanță. Deciziile stabile aparțin în [guvernanță](../../governance/ATF_Governance_Library.md), mai degrabă decât completat TODOs.

<a id="j2-gov-provenance"></a>

## J2-GOV-PROVENANCE

** Prioritate: 75/100. Proprietar: istoric de import dovezi.** Manifestul original identifică 170 Hașișuri de surse. O reconstrucție anterioară găsită 168 octeți sursă originali exacti; AuditedAssertions.java și AuditedAssertionsTest.java încă necesită sursa lor istorică exactă.

[manifest istoric](../../../config/provenance/platform-provenance.json) nemodificat este acum separat de [identitatea binară curentă](../../../lib/library-provenance.json). Sursele actuale nu sunt de așteptat să rămână înghețat la o instantaneu pre-librar. Verificarea identității arhivei nu stabilește posesia tuturor obiectelor sursă istorică 170 .

**Closure**

- Localizați o imagine originală imuabilă și verificați fiecare octet sursă înregistrat, inclusiv cele două obiecte lipsă.
- Păstrați baza/identitatea hash și distingeți dovada indisponibilă de neconcordanță.
- Nu înlocuiți hașișurile istorice preconizate cu sursa curentă sau închiderea cererii numai din cadrul controlului manifest.

## Limite de revizuire

Utilizați [contract de revizuire a documentației](../../governance/practices/README_Atf_DocumentationBestPractices.md#review) pentru verificări structurale și semantice. Criteriile de pe această pagină urmăriți lacunele de probe rămase.

## J2-REVIEW-COVERAGE-126

**Prioritate: 65/100. Proprietar: J2 consumator de probe capturate.**

[pachet de revizuire](../../../atf-test-eventuate/src/main/java/atf/eventuate/review/README.md) admite că a capturat API, convergență, mesaj și suite selecții prin profiluri independente și XMLoriginale. SQL și pachete LIVE rămân în afara pilotului. [Poarta de publicare LIVE](../../reporting/ATF_Publication_Gate.md) furnizează aplicații independente și profiluri de artefact.

- Extindeți admiterea numai atunci când un pachet original selectat SQL/LIVE are un profil de proprietate caz, identități native exacte și mutații negative.
- Dovediți că sursa/pararitatea de funcționare/de probă, conservarea originală a FAIL și refuzul de introducere a modificărilor pentru fiecare caz adăugat.
- Păstrați CV-ul concomitent și recuperarea înainte de accident-rezultate în afara oricărei aserțiuni exact-o dată, cu excepția cazului în care un protocol atomic durabil este implementat și testat. Verificatorul existent rămâne doar citit.

**Closure:** fiecare caz adăugat trece original Extent / Fallback paritate și sonde independente de refuz fără reluarea operațiunilor comerciale. Acceptarea aplicației saga necesită încă propria execuție în direct.

## J2-PACKAGE-COHESION-20261209

Testul de guvernanță al reactorului apelează acum regula J0 publicată pentru pachetele Java declarate în sursele de producție și test. Cele cinci teste focalizate au trecut. Al nouălea fișier din modulul de validare anterior omis a generat diagnosticul așteptat.
