# Adnotări privind infrastructura de încercare

## Pe scurt

Kitul de testare clasifică infrastructura de afisare auditata a testelor si a proviziilor native. Adnotarile consumatorilor compun acel contract public cu un adaptor local pentru ciclul de viata.

| Categorie | Anunțuri de raportare |
|---|---|
| Unitate | Un contract nativ concentrat; nicio cerință privind extinderea automată |
| Componentă | Comparații explicite/actuale în auditul standard care poate fi prăbușit |
| Suită de integrare | Selecție finită și un domeniu de aplicare corect de raport deținut în cazul în care configurat |
| LIVE E2E | Dovezi explicite privind optarea și aplicarea efectivă |

## Adaptoare pentru consumatori

- Adnotările de eveniment leagă extensia de aplicare și colectorul cu scop de invocare.
- Adnotările SQL leagă probele componente native JDBC și comparările înregistrate.
- O adnotare compusă trebuie să se ocupe de un singur strat de testare; graficele privind importurile și metaanotarea rămân vizibile pentru guvernanță.
- O suită nu moștenește acceptarea de la un alt consumator sau de la o clasă neexecutată în dependență.

[Ghid Kit de încercare](../../lib/README.TestKit.md), [selecții native](ATF_Testing_Guide.md) și [guvernanță](../../atf-tests/README.md) dețin limitele detaliate.
