# Configurație J2

## Pe scurt

Setări Runtime și politica de guvernanță live aici. Identitatea binară curentă se află lângă JAR/POM perechi în [lib](../lib/README.md); identitatea sursă istorică are propria [Proprietarul provenienței](provenance/README.md).

| Intrare | Responsabilitate |
|---|---|
| [atf.yaml](atf.yaml) | API, Validare, Consola și setări de raport descoperite din rădăcină sau un modul |
| [Politica de guvernanță](atf-governance-policy.json) | Ediția documentației în limba engleză și selecția politicilor native |
| [Unelte](atf-governance-tools) | Cuțite de unelte, încărcător și proveniență comune |
| [Origine istorică](provenance/README.md) | Identitatea la import și controalele privind schimbarea de tip pensionate |

## Descoperire și ieșire

Centrala și raportarea caută cel mai apropiat director și copilul config înainte de a merge în sus. Explicit suprascrie păstrează prioritate. Teste de acceptare nativ descoperirea din toate cele cinci module și rădăcina.

Stabilirea raportului outputDirectoryBase selectează proiectul, păstrând directorul de lucrări/reportări după YAML mutare. Comportamentul implicit de configurare-relativ este diferit. Asserții reține 240 caractere și previzualizarea corpului 12,000; comparația încă mai folosește valori complete înainte de previzualizare.

- Modulele moștenite API/raportare/UI chei de capacitate în YAML nu sunt inventarul reactorului Maven și nu instalați un modul de browser.
- Eventuate LIVE obiective, acreditări și opt-in aparțin propriilor setări și [Rețetă de configurare](../atf-setup/README_Eventuate.md).
