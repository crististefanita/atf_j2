# Consumul de bază în J2

## Pe scurt

Nucleul este o dependență fizică publicată. J2 deține cereri de aplicații și așteptări; nu reconstruiește sursa de bază pentru a-și satisface propria capcană.

| Contract | Autoritatea |
|---|---|
| Versiunea și domeniul de aplicare selectate | [Rădăcină POM](../../pom.xml) și publicat POMs |
| Identitatea binară și sursă | [Dovedirea](../../lib/library-provenance.json) |
| Compatibilitatea consumatorilor | Verificarea contractului/verificărilor de integritate ale bibliotecii native |
| Utilizarea publică | [Ghid central](../../lib/README.Core.md) |

## Configurare

Descoperirea verifică directorul curent și config / în timp ce părinții mers pe jos. [proiect YAML](../../config/atf.yaml) este configurația menținută; o copie de compatibilitate rădăcină ar face prioritate ambiguu.

## Politica de substituție

Kitul de guvernare selectează nucleul C6. Publicațiile calificate Consola C3 și Mock M3 declară C5; consumatorul admite doar acele tuple C5-C6 exacte prin regula comună de compatibilitate Maven.

O combinație arbitrară de proprietar/versiune este respinsă. Publicat POM bytes și înregistrările originale ale producătorilor rămân neschimbate; acceptarea consumatorului este înregistrată separat.
