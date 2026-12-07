# Strategia de testare J2

## Pe scurt

J2 verifică adaptoarele de mesagerie, politicile de observare și efectele SQL. Această strategie stabilește ce poate demonstra fiecare selecție. [Ghidul de rulare](ATF_TestingGuide.md) leagă nivelurile de comenzi și dovezi. [Inventarul tehnic](ATF_Testing_Guide.md) păstrează detaliile selecțiilor.

## Niveluri și limite

| Nivel | Stare sau selecție | Ce susține dovada |
| --- | --- | --- |
| Unitar | Reguli locale și primitive | Rezultate deterministe pentru intrările declarate. |
| Componentă | Trei cazuri MOCK și trei H2/JDBC | Comportamentul controlat și verificarea SQL printr-un observator independent. |
| Integrare | Observator Kafka și citiri SQL reale | Traseul observat pe infrastructură și efectele SQL din perimetrul rulat. |
| E2E | `NOT RUN` | Acceptarea sagăi complete cere HTTP, CDC, efecte persistente și cazurile de business executate. |

Componentele păstrează cazul reproductibil și așteptarea independentă. Rulează separat probele pe infrastructură când afirmația depinde de broker, bază de date sau procese reale.

## Dovezi și execuție

- Consemnează identitatea selecției, rezultatul nativ și așteptarea comparată. Rapoartele Extent păstrează observațiile și limitele execuției.
- Păstrează separat recepțiile componentelor, infrastructurii și sagăi. Admiterea unei probe intermediare susține numai afirmația observată.
- Rulează în staging extern, cu pregătirea și curățarea deținute de selecția respectivă.

[Scopul J2](ATF_J2_Scope.md) · [Dovezi Reporting](ATF_Reporting_Consumer.md) · [Execuție izolată](ATF_Build_And_Execution_Safety.md) · [Rapoarte de testare](testing/reports/README.md)
