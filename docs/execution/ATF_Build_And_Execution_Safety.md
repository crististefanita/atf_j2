# Construire și execuție izolate

## Pe scurt

Live checkout furnizează contextul actual. Un TMP Git de înregistrare director provizii construi / test de ieșire și o instantaneu sursă reverage.

| Etape | Măsuri necesare | Dovezi |
|---|---|---|
| Captură | Înregistrați HEAD, modificări murdare și hașii pe fișier | Munca existentă este păstrată. |
| Etape | Utilizați baza reală Git și copiați sursele curente fără ieșire generată | Nu este nevoie de nici o comitere artificială. |
| Verificare | Rulați selecția nativă afectată și guvernanța necesară | Rezultatele originale și eșecurile rămân disponibile. |
| Reconcile | Comparați hașișurile vii cu baza de referință capturată | Drift este revizuit înainte de orice înlocuire. |
| Promovează | Oferă surse selectate și mutări documentate | Readback se potrivește cu sursa calificată. |

## Fluxul de livrare a sursei

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["Livrare TMP deținută"]
        direction TB
    Live["Instantaneu sursă live"] -->|captură HEAD și hași| Stage["Deținută TMP checkout"]
    Stage -->|executați controale native| Proof["Dovezi originale"]
    Proof -->|compară hașiile curente| Drift["Reconcile derive live"]
    Drift -->|unificare neschimbată sau revizuită| Promote["Livrare selectivă"]
    Promote -->|verifică octeți exacti| Readback["Readback live"]
    end
```

<details>
<summary><strong>Legendă — Întocmire și modificări concomitente</strong></summary>

- TMP primește ieșire generată, un cache de construcție privată și încasări native originale; nici un angajament sintetic nu înlocuiește o bază reală de revizuire.
- O schimbare de sursă făcută în paralel este revizuită înainte de înlocuire. Sincronizarea este o reconciliere per-file, mai degrabă decât o oglindă director sau Git resetat.
- Ultima etapă compară octeți sursă livrate. Ea nu publică artefacte, comite modificări sau certifica acceptarea externă a aplicației.

</details>

<details>
<summary><strong>Referințe — punerea în aplicare și verificarea</strong></summary>

- [Protocol de sincronizare](ATF_Workspace_Synchronization.md)
- [Regulile spațiului de lucru](ATF_Workspace_Rules.md)
- [Guvernanța nativă](../../atf-tests/README.md)

</details>

## Lucrări și procese asociate

- Nu resetați, curățați sau oglindiți un alt checkout. Păstrați indexul său și modificările fără legătură.
- Nu rulați Maven concurente construiește într-o etapă sau refolosiți directorul țintă al altui proces.
- Utilizați un depozit privat Maven pentru consumatorii binari concomitent; seriarizați boottrap și de încărcare nativ JVM atunci când un cache este partajat.
- Nu opriți un motor de rulare, broker, emulator sau un proces străin pentru a obține resurse.
- Evitați ipotezele incrementale numai pe ștampilă de timp după o reîmprospătare a sursei; utilizați o nouă etapă atunci când identitatea clasei este incertă.

## Configurare și ieșire

[config/atf.yaml](../../config/atf.yaml) este descoperit din directoarele modulului. Baza sa explicită de ieșire din spațiul de lucru păstrează traseele de raportare în directorul de artefacte al proiectului după mutarea YAML .

| Date | Locația curentă |
|---|---|
| Runtime YAML | config/atf.yaml |
| Perechi și manifest publicate | lib/ lib/ |
| Istoricul inițial al importului de surse | configurare/provenție/ |
| Construcția/cache-ul/reportările agentului | Stadiul TMP deținut |

## Raport și revizuire a documentelor

- Păstrați HTMLoriginal , rezultate native, rander și identitatea binară exactă.
- Inspectați suprafețele de raport modificate în TAB MCP: proprietate, dezvăluire, tastatură, defilare, verdict și link-uri profunde.
- Portile de documentare verifica structura, limba, diagramele si obiectivele locale reale; o verificare link nu stabileste acceptarea de afaceri.
- Păstrați timpul de execuție, publicarea probelor și culoarea finală distincte; păstrați necunoscut față de zero măsurat.

[Regulile spațiului de lucru](ATF_Workspace_Rules.md) și [integrarea bibliotecii](../../lib/README.md) completează acest proces.
