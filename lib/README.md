# Biblioteci de platforme ATF

## Pe scurt

J2 consumă șase perechi fizice JAR/POM . Java 21 și Maven rezolvă dependențele tranzitive declarate; consumatorul nu reconstruiește sursa de producător.

| Artifact selectat | Ghid | Responsabilitate |
|---|---|---|
| atf-core:1.0.0-c6 | [Nucleu](README.Core.md) | Configurație, HTTP, JSON și primitivele ciclului de viață |
| atf-reporting:1.0.0-j27 | [Raportare](README.Reporting.md) | Porturi de probe publice și de extindere/retragere |
| atf-console:1.0.0-c3 | [Consolă](README.Console.md) | Diagnosticarea configurată a consolei |
| atf-mock:1.0.0-m3 | [MockCity in New York USA](README.Mock.md) | Dispozitive de fixare finită determinantă HTTP |
| atf-test-kit:1.0.0-k6 | [Kit de încercare](README.TestKit.md) | Comparații înregistrate și ciclul de viață neutru JUnit |
| atf-governance-kit:1.0.0-g19 | [Kit de guvernanță](README.Governance.md) | Controale portabile invocate de testele native ale consumatorilor |

## Integrare

De la un checkout TMP deținut, Maven validează instalează fiecare test de utilizare real adiacent POM și JAR în depozitul de date writable selectat. Păstrați domeniul de aplicare al dependenței în fiecare apelant: sprijinul principal folosește compilarea; adaptoarele de testare native utilizează testul. Reîncărcați proiectul Maven rădăcină în IntelliJ cu același JDK și depozit.

~~~powershell
mvn -B -ntp -N validate
~~~

Niciodată să nu generezi un POMgol publicat. [Compatibilitatea miezului](../docs/architecture/ATF_Core_Consumer.md) permite doar substituțiile explicit calificate Consola C3 și Mock M3 de la C5 Core declarat la C6 selectat.

## Identitatea și acceptarea

- Păstrați exact o pereche selectată pe bibliotecă, acest index, șase ghiduri numite și [library-provenance.json](library-provenance.json) direct în lib.
- Rădăcina POM selectează versiuni. Provenance identifică hașii binare, intrările producătorului și domeniul de aplicare al fiecărei chitanțe.
- Additive POM bytes sunt protejate de .gitattributes. Acceptarea nativa compara perechi fizice, încorporat POMs, încărcat CodeSource și mutații respinse.
- Calificarea producătorului este separată de executarea de către consumator. O declarație de dependență nu execută testele producătorului nativ de un JAR.
- [Importuri istorice de surse](../config/provenance/README.md) nu sunt inventarul reactorului curent.

<a id="shared-library-source"></a>
<a id="source-and-feedback-ownership"></a>

## Proprietatea sursei și a feedback-ului

J0 deține core, Reporting, Console, Mock, Test Kit și Guvernanță Implementarea Kit și regresiile lor native. [manifest local](library-provenance.json) înregistrează identitatea producătorului. [feedback-ul bibliotecii J2](../docs/feedback/libraries/README.md) păstrează acceptarea consumatorilor și predarea proprietarului, fără a multiplica un backlog producător.
