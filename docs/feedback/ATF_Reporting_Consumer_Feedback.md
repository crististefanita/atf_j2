# Reporting J2 — adopție și criterii locale

## Pe scurt

J2 verifică adaptoarele și oracolele Eventuate, Mock și SQL. J0 deține biblioteca și regresiile rendererului. [Contractul Reporting](https://github.com/crististefanita/atf_j0/blob/main_RO/atf-reporting/README.md) · [Proveniența binarelor](../../library-provenance.json)

<a id="report-j2-publication"></a>

## Calificarea raportului public Eventuate

**J2 · livrabil pentru [EVT-LOCAL-01](ATF_Eventuate_Feedback.md#evt-local-01--prioritate-90).** [Dosarul public](../testing/reports/README.md) are deja Extent pentru MOCK și SQL H2, recepția E2E Setup Podman și dovada istorică Kafka/MySQL cu eveniment sintetic. Lipsește o rulare calificată a aplicației reale și o comandă reproductibilă care să verifice dosarul înainte de publicare.

1. **Leagă dovezile de aceeași rulare.** În staging, reține un ID de rulare, revizia J2, selecția (clasă sau suită), profilul fără secrete, rezultatele native Surefire și fișierul Extent. În recepția publică, consemnează identitatea testelor, contoarele, verdictul și amprentele fișierelor publicate. Păstrează recepția nativă integrală în staging și elimină datele private din copia publică.
2. **Verifică ce se vede în Extent.** În fiecare caz, prezintă distinct răspunsul HTTP, evenimentul Kafka corelat și efectele SQL citite independent. Oracolul verifică toate cele trei cazuri și aserțiunile de business pentru fiecare, inclusiv ultimul rând din tabele. Păstrează faza și cauza originală la eșec. Folosește `atf-reporting`; regresiile generice ale rendererului merg la J0.
3. **Respinge dovezile incomplete.** Adaugă un control valid și verificări negative pentru XML absent ori cu skip, raport din altă rulare, număr de cazuri divergent, o aserțiune ori un fișier lipsă, o probă sintetică etichetată E2E aplicație și metadate private rămase în copia publică. Rezultatul nativ, auditul raportului și verdictul de publicare rămân câmpuri distincte. Un laborator indisponibil apare ca `NOT RUN`, cu precondiția care a blocat execuția.
4. **Publică dosarul minim.** Actualizează [indexul stabil](../testing/reports/README.md) cu recepția și HTML-ul calificat, comanda de reproducere și perimetrul. Verifică descărcarea integrală, amprenta și afișarea aserțiunilor din copia publicată. Păstrează separat o anexă numai când aduce o dovadă necesară care lipsește din Extent.

**Închidere.** Suita LIVE și rulările individuale au dovada cerută în EVT-LOCAL-01. Gate-ul acceptă controlul valid, respinge mutanții și confirmă că indexul public deschide fișierele calificate.

<a id="report-j2-adoption-62--prioritate-89"></a>

## Profil explicit — contract consolidat

[Contractul profilurilor explicite](../ATF_Eventuate_Testing.md#acceptanța-raportului) păstrează oracolele de business, diagnosticul legacy și referința la matricea verificată.

<a id="report-j2-timing-83--prioritate-88"></a>

## Contracte consolidate

[Contractul temporal](https://github.com/crististefanita/atf_j0/blob/main_RO/atf-reporting/README.md#originea-duratelor-sub-o-faz%C4%83-capturat%C4%83) și [contractul de afișare](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/reporting/ATF_Reporting_Display_Contract.md) rămân la J0.

<a id="sql--handoff-către-j0-și-adoptare-ulterioară"></a>

## SQL — proiecție semantică și bugete

Captura typed JDBC și oracolele aplicației există în J2. [REPORT-SQL-STEPS-116](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/feedback/ATF_Reporting_Feedback.md#report-sql-steps-116--query-uri-%C8%99i-rezultate-auditabile)
și [probele neutre SQL](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/feedback/reporting/ATF_Reporting_Tests_Feedback.md#report-test-sql-steps-116--probe-dedicate-sql) rămân la J0.

După livrarea lor, adaptorul proiectează aceeași captură JDBC, fără replay SELECT. Bugetele propuse query 4.096, binds 2.048,
rezultate 16.384 și payload 1.048.576 nu sunt încă proprietăți HTML disponibile; assertions 240 rămâne separat.

## Geometria RESULT

[REPORT-FALLBACK-RESULT-WIDTH-101](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/feedback/ATF_Reporting_Feedback.md#report-fallback-result-width-101--regresie-geometric%C4%83-pentru-badge)
rămâne distinct: badge-ul Warning trebuie măsurat în celulă și wrapper, la viewport normal și panou îngust, cu mutant geometric refuzat.
