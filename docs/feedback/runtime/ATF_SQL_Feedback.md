# SQL

## Pe scurt

Interogatorie/clinici tipate, capturi imuabile delimitate și cauze originale de execuție sunt implementate în [SQL](../../../atf-sql/README.md). H2, MySQL sintetic și calificare aplicație-schemă păstrează proveniență distinctă. Nativ SQL HTML aparține [J0 handoff](../libraries/ATF_Reporting_Consumer_Feedback.md).

<a id="sql-application-witness-118"></a>

## SQL-APPLICATION-WITNESS-118

**Priority: 85/100. Proprietar: J2 Eventuate schema mapping.**

, [Maper LIVE](../../../atf-test-eventuate/src/main/java/atf/eventuate/live/sql/LiveSqlWitness.java) colectează fotografii generice interne. LiveSqlSnapshot păstrează șabloane de interogare, legături numerice și rânduri de domenii. IDs, metadatele coloanei și câmpurile de rezultat/închidere perquery.

Cohorta pregătită a verificat schema, granturile și ambele. SELECTs în toate cele trei scenarii, individual și în funcție de suită. [cititor încorporat](../../../atf-test-eventuate/src/main/java/atf/eventuate/sql/README.md) încă mai folosește direct JDBC și schema lui de fixare.

- Păstrați capturi brute, legături tastat, executare IDs, rânduri anterioare, rezultate și curățare prin proiecție domeniu, inclusiv un al doilea SELECT eșuat sau mapper.
- Reutilizați execuția generică în cititorul încorporat numai în timp ce păstrați contractul existent; schema de afaceri rămâne în afara generic SQL.
- Atât LIVE SELECTs ia deja timp de la un termen limită. Exercițiu care termenul limită în două conexiuni și dovedi cartografiere eșuată și a refuzat publicarea fără a repeta SELECT.

**Rămâne închidere:** rețineți capturile brute comandate alături de proiecția domeniului și dovediți că un al doilea SELECT eșuat sau mapper cu dovezi numai-citire. Martorul nominal domeniu este deja calificat.

## SQL-DRIVER-CONTRACT-119

**Priority: 77/100. Proprietar: SQL și consumatorul de șofer adoptiv.** H2/MySQL dovezi nu este calificarea de drivere arbitrare JDBC . Anulează, LOB streaming, aplauze și citire-au doar semantică specifice șoferului.

Extinde matricea doar pentru un driver adoptat efectiv: conexiune lentă, blocat ResultSet, avort nesusținut, închidere și tamponare a eșuat. Expirare separată client, închidere confirmată de resurse și anulare server. Un rând parțial eșuat păstrează rândurile anterioare complete; capturarea unui rând parțial necesită un model nou explicit.

- **Closure:**
- Fiecare conducător auto declarat are negative finite și proveniență reală.
- Nu confundați alocarea de către conducător a sarcinilor cu limitele de sarcină utilă reținute.

<a id="sql-diagnostic-capture-120"></a>

## SQL-DIAGNOSTIC-CAPTURE-120

**Prioritate 82/100 · responsabil proiecția diagnosticului SQL.** Mesajele din SqlSnapshot.Failure și descrierile excepțiilor suprimate rămân în afara bugetului pentru interogare, parametri, metadate și celule. O captură controlată de 256 de unități a păstrat un mesaj principal de 1,048,576 de caractere, 64 de descrieri secundare de 525,760 de caractere în total, identitatea Throwable și o singură încercare de conexiune.

Adăugați un prefix clar, limita secundară și metadate omisiune. Păstrați original Aruncabil neschimbat și accesibil pentru proprietarul său. Dovediți mesaje uriașe, multe cauze suprimate și curățare simultan/scădere, cu omisiunea vizibilă în fotografii și ambele artefacte de consum.

- **Closure:**
- Diagnosticele capturate se supun politicii lor, în timp ce identitatea excepției rămâne intactă.
- Capturarea JDBC , interogarea HTML / bugetele de rezultate și aserțiuni previzualizare 240 sunt independente.
- Aceasta nu pretinde alocarea limitată a conducătorilor auto.

## SQL-HARNESS-DIAGNOSTICS-122

**Priority: 79/100. Proprietar: SQL suport de acceptare a testului.** Prima matrice s-a oprit cu o identitate opacă MutableTestExecutionSummary eșec, în timp ce HTML a reținut SQLTimeoutException. O matrice izolată ulterior a trecut 12 rapoarte/36 invocări cu patru eșecuri intenționate; că PASS nu șterge prima defecțiune sau stabilește stabilitatea momentului.

Persist cazul selectat, cauza original / suprimat, așteptat / observat JUnit și contele de containere, traseul exact artefact și o chitanță parțială înainte de ieșirea timpurie. Dovediți configurare / eșec de containere, tip excepție greșit, temporizare și publicare eșuată. Reutilizați mecanica neutră numai după aceste contracte de beton; SQL așteptări și oracule artefact rămâne nativ.

**Closure:** o matrice eșuată expune cauza originală și dovezile parțiale, fără a mări bugetul sau ascunde invocarea eșuată.
