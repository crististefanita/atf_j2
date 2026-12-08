# Contractul de raportare pentru J2

## Pe scurt

Comparațiile deținute de aplicații decid rezultatul testului. Raportarea primește fapte capturate și evaluează verificările prin porturile sale publice, apoi publică artefactul original Extent sau Reducere.

| Limite | Comportament necesar |
|---|---|
| Aplicare | Valori și proveniență preconizate explicite |
| Kit de încercare | O comparație cu valoarea completă și reconcilierea fazelor |
| Editor | Identitatea scenariului, faza, cauza și calendarul captat |
| Renderer | Prezentarea fidelă, redactarea, dezvăluirile și navigarea |
| Inspecție | Original HTML și a verificat independent rezultatul nativ |

## Interpretează verdictele

| Observare | Autoritatea de rezultate |
|---|---|
| O încercare se ocupă în mod deliberat și verifică o eroare | Afirmările native pot confirma PASS. |
| O eroare de execuție scapă încercării | FAIL Native păstrează cauza și orice comparație anterioară. |
| O sondă negativă controlată verifică refuzul | Sonda poate trece în timp ce invocarea sa capturată rămâne FAIL. |
| Retrimiterea sau publicarea nu este disponibilă | Păstrați original HTTP/JDBC rezultat și înregistrați eșecul artefact. |

## Prognoze J2

Hărțile [Ghid de proiecție Eventuați](../../atf-test-eventuate/src/main/java/atf/eventuate/reporting/README.md#find-the-evidence-in-a-report) au capturat HTTP, convergența, Kafka și SQL pentru a raporta secțiunile. Pentru un caz SQL-doar, utilizați [Profilul de acceptare al modulului SQL](../../atf-sql/README.md#native-verification).

## Inspecție

Verificați scenariul și proprietatea de fază, toate rândurile de aserțiuni, dezvăluirea independentă, tastatura, defilarea și navigarea Fails. Inspectați atât renders după un adaptor relevant sau schimbarea aspectului.

[Afișează](ATF_Reporting_Display_Contract.md) și [captură](ATF_Evidence_Capture_Contract.md) definesc limitele rămase.
