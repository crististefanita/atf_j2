# Sincronizarea selectivă a spațiului de lucru

## Pe scurt

J0 menține sursele bibliotecii comune și regresiile native. J2 primește artefacte identificate și verifică propria politică de mesagerie/SQL , adaptoare și selecții.

| Responsabilitate | Proprietarul sursei | Acțiunea consumatorilor |
|---|---|---|
| Core, Reporting, Console, Mock, Test Kit, Guvernanță Kit | J0 | Adoptă perechea fizică și identitatea originală a producătorului. |
| Eveniment, SQL și configurare | J2 | Verificați limita autorului și politica explicită de laborator. |
| Convenții privind documentația | Practici partajate, proprietate locală | Reconcile contracte și obiective reale; păstrați J2 fapte. |

## Protocolul de livrare

1. Capturarea hashes live și starea Git înainte de construirea în TMP.
2. Selectați o pereche publicată; păstrați POM și dependențe tranzitive.
3. Păstrați câmpurile originale ale producătorului și adăugați o înregistrare separată a acceptării de către consumator.
4. Bootstrap perechea reală într-un depozit privat Maven și verifica CodeSource/hash.
5. Rulați ambalaje native și componente de aplicare relevante; inspecta afectat HTML atunci când se schimbă comportamentul.
6. Reconcile drift live și să promoveze surse selectate, mutări și înregistrări retrase cu readback.

## Căi de demonstrare

[lib/library-provenance.json](../../lib/library-provenance.json) rămâne interpretat în raport cu rădăcina proiectului, chiar dacă manifestul este în lib. O lib /... cale înregistrată nu trebuie să devină lib/lib /....

Identitatea istorică a importurilor de surse este păstrată octet-for-byte în [configurare/revenire](../../config/provenance/README.md). Nu impune hașișuri vechi ale modulului sursă după ce aceste module devin binare.

## Reținerea probelor

- Ghidurile actuale descriu contractele, mai degrabă decât un jurnal de presă acumulat.
- Sigiliile sursă de producător și calificarea nativă rămân fapte originale. Acceptarea locală își numește propria selecție și producție.
- Notele de verificare supersedate sunt păstrate în arhiva de pensii a persoanelor înregistrate prin proveniență.
- O promovare per-file de succes nu este o tranzacție în toate spațiile de lucru.
