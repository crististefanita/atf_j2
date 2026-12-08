# Pilotul local LangGraph pentru J2

## Pe scurt

Pilotul verifică o execuție Eventuate MOCK deja capturată. Extrage citări din sursă, salvează un checkpoint și reia într-un proces nou verificarea nativă, numai în citire, a dovezilor.

| Componentă | Responsabilitate |
|---|---|
| [pilot.mjs](pilot.mjs) | Limitele grafului, admiterea checkpointului și trimiterea la revizuire umană sau refuz |
| [review-inputs.mjs](review-inputs.mjs) | Înregistrările imuabile asociate execuției și identitatea intrărilor |
| [source-context.mjs](source-context.mjs) | Captura surselor redactate și citările UTF-8 exacte din documentele selectate |
| [native-review.mjs](native-review.mjs) | Classpath-ul J2 explicit și comanda nativă numai în citire |
| [pilot.test.mjs](pilot.test.mjs) | Testele controlate de protocol și calificarea activată explicit, cu dovezi originale |

## Contextul sursei și asocierea dovezilor

| Limită | Ce face pilotul |
|---|---|
| [Politica de context](../../../../config/review-policy.json) | Selectează trei documente de referință și patru identificatori ai cazurilor MOCK capturate. |
| [Extragerea citărilor](source-context.mjs) | Folosește prima potrivire locală a unui termen din interogare sau începutul documentului dacă lipsește potrivirea. Returnează fragmente delimitate, cu intervale de linii și hash-uri. |
| [Identitatea checkpointului](pilot.mjs) | Leagă octeții intrărilor redactate, identitatea Git, politica și interogarea, dovezile originale și verificatorul pregătit. |
| [Verificarea nativă](native-review.mjs) | Rulează cititorul dovezilor capturate cu un classpath explicit și compară rezultatul delimitat cu codul de ieșire al procesului. |

Fișierele sursă care nu sunt citate contribuie și ele la identitatea sursei. [Diagrama revizuirii](../../../../docs/governance/ATF_Evidence_Review.md#local-langgraph-review-boundary) arată cum se folosește această identitate la reluarea din checkpoint.

## Pregătirea în afara checkoutului

Folosiți Node, npm și Java 21. Calificarea folosește Node 24.22.3 și fișierul de blocare exact pentru LangGraph 1.7.7. Instalați dependențele Node într-un runtime extern nou, separat de ciclul Maven.

~~~powershell
$runtime = Join-Path $env:TEMP 'j2-review-<unique>'
New-Item -ItemType Directory -Path $runtime
Get-ChildItem -LiteralPath 'atf-tests/src/test/review' -File | Copy-Item -Destination $runtime
npm ci --prefix $runtime --ignore-scripts --no-audit --no-fund
node --test --test-reporter=spec "$runtime/pilot.test.mjs"
~~~

Înlocuiți substituentul cu un identificator nou. Dacă distribuția expune npm ca punct de intrare JavaScript, puteți apela npm-cli.js prin Node.

## Pregătirea dovezilor originale

| Intrare | Proveniență și pregătire |
|---|---|
| HTML original și XML Surefire | O singură execuție de componentă deterministă sau de suită într-un checkout dedicat în TMP |
| Director extern de dovezi și bundle.json | Copiați octeții originali și consemnați căile relative și hash-urile SHA-256. |
| Selecție | Cazul api, convergence, message sau suite. Motorul EXTENT sau FALLBACK. Includeți proba intenționată. |
| Fișierul classpath extern | Valoarea completă a proprietății surefire.test.class.path din XML-ul original al modulului |

<details>
<summary><strong>Classpath și domeniu</strong></summary>

Adaptorul elimină un separator final Surefire și refuză intrările interioare goale. Furnizați classpath-ul efectiv, cu adaptorul de test compilat. O intrare wildcard sau directorul curent implicit schimbă limita de admitere.

Verificatorul refuză selectorii și probele pe care nu le acceptă. Admiterea SQL nativă și LIVE are trasee de verificare separate.

</details>

<details>
<summary><strong>Formatul pachetului — o singură execuție originală selectată</strong></summary>

~~~json
{
  "schemaVersion": 1,
  "selection": {"case": "api", "renderer": "EXTENT", "probe": "none"},
  "html": {"path": "original.html", "sha256": "<64 lowercase hex characters>"},
  "junit": [{"path": "original.xml", "sha256": "<64 lowercase hex characters>"}]
}
~~~

</details>

## Pauză și reluare

Furnizați căi explicite pentru runtime-ul Java pregătit, classpath, dovezi și checkpoint. Păstrați checkpointul în afara checkoutului sursei și a directoarelor de dovezi și runtime.

~~~powershell
node "$runtime/pilot.mjs" pause --root '<owned-checkout>' --runtime '<java-executable>' --classpath '<classpath-file>' --evidence '<original-bundle-directory>' --checkpoint '<external-checkpoint.json>' --query 'Eventuate native evidence'
node "$runtime/pilot.mjs" resume --root '<owned-checkout>' --runtime '<java-executable>' --classpath '<classpath-file>' --evidence '<original-bundle-directory>' --checkpoint '<external-checkpoint.json>' --query 'Eventuate native evidence'
~~~

| Observație | Semnificație |
|---|---|
| PAUSED | Citările originale și identitatea completă a intrărilor selectate au fost salvate înainte de verificarea nativă. |
| HUMAN_REVIEW | Rezultatul nativ capturat și profilul independent al artefactului concordă pentru cazul și proba declarate. |
| NATIVE_REFUSAL | Verificatorul nativ a refuzat pachetul capturat, iar graful păstrează refuzul. |
| Eroare de proces | A eșuat intrarea, checkpointul, runtime-ul sau publicarea, iar acceptarea rămâne nefinalizată. |

Intrările modificate sunt respinse înainte de verificarea nativă sau de reutilizarea rezultatului păstrat. [Contractul checkpointului](../../../../docs/governance/ATF_Evidence_Review.md#captured-evidence-adapter-contract) definește asocierea exactă și limitele de recuperare.

<a id="native-qualification"></a>

## Calificarea nativă

Furnizați descriptorul extern ATF_PILOT_NATIVE_CASE și cereți zero cazuri omise. În lipsa descriptorului, testul final omite calificarea nativă, iar testele controlate de protocol rulează în continuare.

| Control de calificare | Dovadă necesară |
|---|---|
| PASS original și FAIL nativ intenționat | Profilurile independente concordă cu ambele rezultate originale. FAIL-ul intenționat rămâne vizibil în nativeFailures. |
| Dovezi refuzate sau modificate | Verificatorul le respinge și păstrează refuzul. |
| Proces nou și reluare serială repetată | Checkpointul reia aceleași intrări asociate și reutilizează rezultatul finalizat. |

<details>
<summary><strong>Intrările descriptorului</strong></summary>

Furnizați rădăcina, runtime-ul Java, argumentele native originale, codul de ieșire așteptat, argumentele pilotului și căi noi pentru checkpointuri. Păstrați octeții originali și corespondența dintre sursă și execuția nativă alături de descriptor.

</details>

[Contractul de revizuire și diagramele](../../../../docs/governance/ATF_Evidence_Review.md) · [Adaptorul nativ](../../../../atf-test-eventuate/src/test/java/atf/eventuate/tests/support/review/NativeReviewCommand.java)
