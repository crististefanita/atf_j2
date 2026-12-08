# Configurarea laboratorului Eventuate

## Pe scurt

Rețeta reutilizează brokerul Kafka la distanță și pornește numai resursele care aparțin explicit laboratorului. Alegeți traseul minim care răspunde la întrebarea de verificare.

| Traseu | Ce poate demonstra |
|---|---|
| Numai baza de date | Serviciul MySQL al laboratorului poate porni. |
| Probă de infrastructură | Probele folosesc Kafka și MySQL reale cu un eveniment de business sintetic. |
| Selecție nativă a aplicației | O invocare Eventuate într-un laborator pregătit furnizează dovezi originale HTTP, Kafka și SQL pentru [calificarea publicării](../docs/reporting/ATF_Publication_Gate.md). |

| Traseu de rețea | Adresă și scop |
|---|---|
| VM către Podman | 192.168.56.1:8888, API-ul existent al laboratorului |
| VM către Kafka | 192.168.56.1:19092, puntea externă separată |
| Container către Kafka | atf-j2-kafka:29092 în rețeaua existentă |
| Container către SQL | atf-j2-eventuate-db:3306, utilizatorul atf_reader cu drept de SELECT și port disponibil numai în rețeaua internă |

## Puncte de intrare reutilizabile

| Punct de intrare | Responsabilitate |
|---|---|
| [Profil](config/eventuate-live.json) | Commit fixat din amonte, amprentele imaginilor, proprietarul și limitele de memorie |
| [Compilare](Build-EventuateApplication.ps1) | Arhiva exactă din amonte, compilarea Gradle pe Linux și hash-urile din TMP |
| [Pornire](Start-EventuateLive.ps1) | Baza de date proprie și pornirea opțională a aplicației și CDC |
| [Verificarea disponibilității](Wait-EventuateApplication.ps1) | Starea HTTP și CDC în citire, plus calificarea liderului în bugetul de pornire existent |
| [Export](scripts/Export-EventuateRuntime.ps1) | Runtime Java, YAML explicit și manifest exact la nivel de octet |
| [Probă](Run-EventuateAcceptance.ps1) | Probă restrânsă pe Kafka și MySQL reale, cu un eveniment de business sintetic |
| [Componente offline](tests/Test-EventuateSetupComponents.ps1) | Profil, controlul memoriei și eșecurile primare sau secundare la consemnarea rezultatului |

Scripturile rulează silențios, fără cereri de elevare sau ferestre noi. Furnizați fiecărei comenzi un OutputDirectory nou în TMP și păstrați ATF_SETUP_RECEIPT. Scripturile validează specificația și operează doar resursele explicit atribuite laboratorului.

## Execuție incrementală

~~~powershell
./atf-setup/Start-EventuateLive.ps1 -DatabaseOnly -OutputDirectory "$env:TEMP/atf-eventuate-db-<unique>"
./atf-setup/tests/Test-EventuateSetupComponents.ps1 -OutputDirectory "$env:TEMP/atf-eventuate-offline-<unique>"
~~~

Înlocuiți substituentul cu un identificator nou.

<details>
<summary><strong>Rulați proba de infrastructură</strong></summary>

- Compilați testele consumatorului în TMP.
- Transmiteți fișierul SurefireXml original și un OutputDirectory nou către Export-EventuateRuntime. Scriptul rezolvă valoarea completă a proprietății surefire.test.class.path.
- Transmiteți RuntimeDirectory exportat și încă un OutputDirectory nou către Run-EventuateAcceptance.

</details>

| Operație | Memorie minimă disponibilă |
|---|---:|
| Compilarea din amonte | 1,800 MiB |
| Numai baza de date | 768 MiB |
| Probă restrânsă | 512 MiB |
| Aplicația completă | 2,560 MiB |

Controlul citește MemAvailable și refuză pornirea dacă memoria disponibilă este insuficientă. Limitele containerelor se verifică pentru combinația concretă dintre aplicație și CDC. Păstrați containerele care aparțin altor lucrări în funcțiune.

## Limitele raportării și ale aplicației

[eventuate-report.yaml](config/eventuate-report.yaml) se exportă ca config/atf.yaml, intră în calculul hash-urilor și se transmite explicit. Aserțiunile afișează 240 de caractere, iar captura generică a corpului are limita de 12,000. Verificarea infrastructurii compară exact identitățile și contoarele în Extent și în motorul alternativ, iar trunchierea sau schimbarea verdictului determină refuzul.

- Fișa consemnează separat verdictul execuției native, auditul artefactelor și starea aplicației. Un SELECT încheiat își păstrează verdictul la publicare.
- Dovezile istorice acoperă rularea restrânsă de infrastructură. Fiecare rulare nouă cere propria fișă, iar STARTED_REQUIRES_READINESS cere în continuare acceptarea sagăi.
- [Criteriile deschise ale aplicației](../docs/feedback/runtime/ATF_Eventuate_Feedback.md) acoperă starea de pregătire, schema fixată, cazurile individuale, suita și curățarea. [Configurarea gazdei și a VM-ului](prerequisites/README_Remote_Host.md) explică rețeaua și drepturile de administrator. [Contractul de configurare](../docs/execution/ATF_Setup_Contract.md) definește limita operațională.

## Selecții native ale aplicației

Compilați și instalați reactorul afectat dintr-un checkout dedicat în TMP, cu un depozit Maven privat.

| Pas | Intrări | Ce se păstrează |
|---|---|---|
| [Sigilați runtime-ul](Prepare-EventuateSelectionRuntime.ps1) | MavenHome, MavenRepository, SurefireXml original și OutputDirectory nou | Clasele compilate, dependențele, configurația și identitatea sursei |
| [Executați o selecție](Run-RemoteEventuateSelection.ps1) | RuntimeDirectory, Selection, Renderer și OutputDirectory nou | XML-ul Surefire, jurnalul, HTML-ul original și fișierul însoțitor al raportului după scriere |
| [Calificați originalele](Review-EventuateSelection.ps1) | RuntimeDirectory, Selection și OriginalRunDirectory | Rezultatul calificării și, cu PublicDirectory, copiile din lista permisă |

Pentru aplicație folosiți live-approved, live-insufficient, live-unknown sau live-suite. Selecția mock-suite păstrează proveniența datelor de test.

| Control | Contract |
|---|---|
| Pachetul de execuție | Hash-urile exacte ale arhivei și manifestului, plus intrările sursă nemodificate. Originea cache-ului se păstrează. |
| Rularea nativă | Container nou atribuit execuției, rețea verificată și JRE fixat. Procesele străine rămân intacte. |
| Dreptul de curățare | [Permisiuni explicite](scripts/Initialize-EventuateCleanup.ps1) după crearea tabelelor aplicației, cu SELECT și DELETE pe trei tabele |
| Probă de refuz înainte de execuție | Proba orders-unavailable direcționează numai endpointul de stare al testului către un port loopback închis. Serviciile continuă să funcționeze. |
| Curățarea la eșec | Proba after-witness injectează o excepție în test după capturarea efectelor finale reale din Kafka și SQL. Verdictul nativ original rămâne FAIL. |

- Bugetul de business rămâne 15 secunde, iar limita de citire rămâne 2 secunde. Curățarea respectă limita de citire existentă, păstrează efectele încă incerte și operează numai asupra identităților exacte ale cazului. POST-ul rămâne o operațiune cu o singură trimitere.

- Setați local ATF_EVENTUATE_CLEANUP_PASSWORD la o valoare privată de 20-128 de caractere în format base64url. După pregătirea schemei, rulați Initialize-EventuateCleanup pentru a seta parola contului și permisiunile limitate. Folosiți aceeași valoare la selecțiile LIVE și reconciliere.

- [Reconcilierea explicită a datelor cazului](Reconcile-EventuateOwnedData.ps1) primește RuntimeDirectory, OriginalRunDirectory și un OutputDirectory nou. Verifică execuția originală eșuată, observă identitățile exacte în limita de citire existentă și scrie o fișă separată. XML-ul și HTML-ul originale păstrează verdictul nativ FAIL.

- [Recover-EventuateApplication](scripts/Recover-EventuateApplication.ps1) recuperează în citire o compilare din amonte deja finalizată, atribuită laboratorului. Verifică arborele sursă fixat, consemnează transformările strict UTF-8 limitate la CRLF și calculează hash-urile JAR-urilor efective. Dovada califică recuperarea compilării existente.
