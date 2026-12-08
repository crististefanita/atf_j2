# Codul ATF și practicile de testare

## Pe scurt

Păstrați observațiile, așteptările și responsabilitățile separate. Reutilizați un mecanism de platformă existent înainte de a adăuga o implementare specifică consumatorului.

## Proprietate

- Codul principal detine comportament reutilizabil, valori tastate si adaptoare de aplicatie; domeniul de aplicare de test detine JUnit, scriitori de fixare si acceptare nativ.
- SQL deține capturi generice JDBC ; Evenimentul deține cartografiere schema și așteptări de afaceri.
- Algoritmele bibliotecii și regresiile producătorilor nativi rămân la J0; J2 își păstrează politica explicită și testele de consum.
- Păstrați pachetele coezive în cadrul bugetului aplicat de opt clase; împărțite pe responsabilitate mai degrabă decât creșterea limitei.

## Execuție și eșecuri

- Utilizați un singur termen de mai mult de o singură citire delimitată. Nu îl reînnoiți la fiecare rejudecare.
- Nu reluați mutațiile pentru a produce un raport sau pentru a recupera dovezi.
- Păstrați excepția originală; eșecurile de curățare și publicare sunt secundare atunci când execuția a eșuat deja.
- Păstrați dovezi complete, incomplete, eșuate și indisponibile distincte.
- Observațiile nemutabile nu trebuie să păstreze Conexiunea, Declarația; ResultSet sau datele de bază ale persoanei care a sunat.

## Aserții

- Comparați valorile complete o dată înainte de redactare sau formatare previzualizare.
- Controalele componentelor și E2E publică comparațiile standard preconizate/actuale.
- Testele unitare se califică pentru un contract mic și nu publică automat Extent.
- O eroare de transport/SQL poate aparține unei încercări de trecere; o eroare neconsumată rămâne defectă.

## Verificarea și întreținerea

Utilizați cea mai mică selecție nativă care demonstrează schimbarea, apoi suita afectată necesare. Păstrați cazuri negative și reparate; nu produce verde prin renunțarea la un cec sau revigora un hash istoric.

Configurarea și modificările traseului necesită cititori reali și elemente de fixare pentru a muta împreună. Urmați [proces de construire](../../execution/ATF_Build_And_Execution_Safety.md) și [limita de guvernanță](../ATF_Governance_Library.md).
