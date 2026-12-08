# Proveniența importurilor de sursă

## Pe scurt

[platform-provenance.json](platform-provenance.json) păstrează înregistrarea originală a importului sursă, byte-for-byte. Căile sale înregistrate rămân relative la rădăcina proiectului, chiar dacă înregistrarea este stocată aici.

## Semnificație și verificare

- Complicația bazei și vechile hașișuri per fișier identifică instantaneul importat.
- Mai multe module vechi au devenit biblioteci publicate; căi vechi lipsă nu definesc reactorul de astăzi sau un set de surse curente acceptat.
- [De proveniență bibliotecă](../../lib/library-provenance.json) leagă acest fișier istoric de SHA-256 și identifică separat perechile fizice curente.
- Guvernanța nativă verifică POM-ul actual, identitatea reală a bibliotecii, proprietatea locală și hash-ul arhivă conservat.

## Întreținere

Nu reîmprospăta hașișurile istorice pentru a face schimbarile de sursa curent trece. Evolua cod de autor prin politica actuală și să păstreze fapte vechi de import ca istorie; muta sau retrage recordul numai cu proveniență explicită și modificări cititor.

## Controale istorice privind schimbarea de probe

[Comenzile originale YAML](test-change-controls.yaml) păstrează IDsoriginal, baze, motive și expirare. Acestea sunt înregistrări istorice, mai degrabă decât o autorizație eligibilă pentru baza de revizuire curentă. Manifestul păstrează hash arhiva lor și hash Markdown original.

[registru curent](../../docs/governance/ATF_Test_Changes_Baseline.md) și feedback-ul proprietarului dețin controale prezente. [Recuperarea istorică a sursei](../../docs/feedback/quality/ATF_Documentation_Feedback.md#j2-gov-provenance) rămâne deschis pentru două obiecte sursă originale; un control arhivă numai nu-l închide.
