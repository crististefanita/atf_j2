# Adăugarea unui test API pentru Eventuate

## Pe scurt

Definește mai întâi așteptarea aplicației, apoi alege un profil explicit de transport. Un dispozitiv de rutare și valoarea așteptată trebuie să rămână independent autor.

## Procedura

1. Compuneți clientul API cu un plan MOCK finit sau cu un executator LIVE explicit.
2. Păstrați o expediere de mutații și o politică de citire limitată.
3. Capturare completă sau terminală a faptelor HTTP prin colectorul de invocare.
4. Comparați rezultatul integral cu contractul de cerere prin aserțiuni înregistrate.
5. Verificați răspunsul nominal, respins/absență și căile de origine.
6. Se adaugă componenta în suita finită și se inspectează raportul după închidere.

## Proprietate

[EventuateApiClient](../../atf-test-eventuate/src/main/java/atf/eventuate/api/EventuateApiClient.java) deține compoziția; Core deține execuția transportului. [Validare](../../atf-validation/README.md) furnizează mecanisme contractuale reutilizabile fără a-și asuma dreptul de proprietate asupra normelor de afaceri Eventuate.

## Verificare

Rulați clasa selectată individual și prin suita sa în TMP. Păstrați proveniența de fixare explicită și nu fabricați HTTP dovezi pentru o componentă legitimă non-HTTP .
