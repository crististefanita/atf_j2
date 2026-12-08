# Calificarea publicării pentru Eventuate

## Pe scurt

Acest pachet califică original Surefire XML, fapte capturate și HTML după execuție. J2 deține așteptările și calificarea aplicației. J0 deține randare de grad și de rezervă.

| Intrare | Responsabilitate |
|---|---|
| [RunIdentity](RunIdentity.java) | Pre-expediere nesecretă UUID, revizie, sigiliu de sursă murdară, selecție, profil și randator |
| [RunAudit](RunAudit.java) | Atașat privat de fapte capturate scris numai după ce raportul s-a încheiat |
| [PublicationGate](PublicationGate.java) | XMLnativ, identitatea, profilul de raport independent și verificarea informațiilor |
| [LivePublicationFacts](LivePublicationFacts.java) | Independent HTTP, client / ordin Kafka, SQL și corelarea de curățare |
| [PublicDossier](PublicDossier.java) | Chitanță Whitelisted, HTMLnecalificat, reverificat de intrare și copiere |

## Să-i dea un refuz

| Ce vede poarta | Adică pentru revizuire |
|---|---|
| Original nativ FAIL și un raport de eșec conform | Audit Native FAIL rămâne vizibil. Auditul de raport poate trece, iar publicarea rămâne BLOCKED. |
| Identitatea de funcționare valabilă, laboratorul neadecvat și dispeceratul de afaceri zero | Aplicație NOT_RUN. Menținerea rezultatului original al execuției și dovezi de pregătire. |
| Dovezi privind infrastructura de fixare sau sintetică prezentate ca LIVE | Dovezile de aplicare sunt insuficiente. Corelațiile reale trebuie să provină din invocarea selectată. |
| READY cu intrări calificate nemodificate | PublicDossier copiază doar report.html original și chitanța lista albă, apoi le citește înapoi. |

Păstrați original XML, fapte capturate, proprietăți de mediu și jurnale în directorul privat run.

## Proprietate și utilizare

[comanda de încercare](../../../../../test/java/atf/eventuate/tests/support/publication/EventuatePublicationCommand.java) deține identități de caz și așteptări de afaceri. [Contracte de publicare](../../../../../test/java/atf/eventuate/tests/unit/publication/PublicationGateContractTest.java) control de refuz al controlului. [protocolul operatorului](../../../../../../../docs/reporting/ATF_Publication_Gate.md) arată fluxul de dovezi nativ-public.
