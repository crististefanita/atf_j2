# Gazda fizică și Windows VM

## Pe scurt

Modelul de lucru ruleaza WSL2/Podman pe fizic Windows si clientul ATF in interiorul VirtualBox oaspete. Evita dependenta de virtualizarea oaspete cuib. Aceste adrese descriu laboratorul inregistrat; verifica adresele reale inainte de a aplica un profil.

| Suprafață | Punct final și scop |
|---|---|
| Windows VM | 192.168.56.101; client, sonde Java și PowerShell |
| Gazda fizică API | tcp://192.168.56.1:8888; furnizarea și inspecția |
| Gazda fizică Kafka | 192.168.56.1:19092; metadate externe și mesaje |
| Gazda Kafka ascultător | 127.0.0.1:19092, conectat explicit la adresa numai gazda |

## Gazda fizică și rutele de oaspeți

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8},"sequence":{"mirrorActors":false,"wrap":true}}}%%
flowchart LR
    subgraph Boundary["Gazda fizică și oaspetele VM"]
        direction TB
    VM["Client Windows VM"] -->|Podman API :8888| API["Gazda fizică Podul API"]
    API -->|furnizarea și controlul| Engine["WSL2 fără rădăcină Podman"]
    Engine -->|deține container| Broker["Broker Kafka"]
    VM -->|Kafka:19092| KafkaRoute["Gazda fizică Pod Kafka"]
    KafkaRoute -->|transmite gazda locală| Broker
    end
```

<details>
<summary><strong>Legendă — două căi de rețea independente</strong></summary>

- Motorul ruleaza pe Windows fizic prin WSL2. Oaspetele foloseste un client la distanta; aceasta ruta nu necesita WSL2 cu cuiburi in interiorul VM.
- Portul API 8888 se ocupă de furnizarea/inspecția. Portul Kafka 19092 poartă metadate externe și mesaje; configurarea Kafka trebuie să păstreze accesul API de lucru.
- Adresele și restricțiile aparțin profilului explicit și rețetei de gazdă fizică. Conectivitatea pentru clienți nu certifică proprietatea firewall-ului gazdă sau reporni persistența.

</details>

<details>
<summary><strong>Referințe — punerea în aplicare și verificarea</strong></summary>

- [Profilul Podman la distanță](../config/remote-podman.json)
- [Profilul Kafka la distanță](../config/remote-kafka.json)
- [Podul fizic](Configure-KafkaHostAccess.ps1)
- [Sondă externă Java](../scripts/Test-KafkaExternal.ps1)

</details>

## Ordinea de configurare

1. Pe Windows fizic, verifica WSL2 și distribuția efectivă Linux găzduind motorul.
2. În această distribuție, verificați fără rădăcină Podman și ruta API din Windows.
3. Păstrați adaptorul NAT pentru internet; permiteți un adaptor separat VirtualBox pentru gazde.
4. Din VM, executați Setup-RemotePodman și sonda sa container.
5. De la VM, începe Kafka cu profilul de la distanță și verifica livrarea internă.
6. Pe Windows-ul fizic, configurați podul Kafka/firewall-ul deținut într-o sesiune deja ridicată PowerShell .
7. Din VM, verificați clientul Java extern și ambele runde complete Kafka la distanță.

## Gazda fizică prezbiteră

~~~powershell
wsl --status
wsl --list --verbose
wsl --distribution '<actual-engine-distribution>' --exec podman info --format json
~~~

Nu presupunem că distribuția este Ubuntu: telecomanda API nu a identificat numele său. Motorul înregistrat a fost Linux amd64/rootless 5.7.0 și clientul oaspete 5.8.3. Serviciul API rulează pe Linux; un client de la distanță Windows nu-l creează.

Verificați adresa de oaspeți înainte de limitarea regulilor firewall. O cale gazdă sau directorul TMP din VM nu există automat pe fizic Windows. Surse de transfer sau lansator exportate explicit singur.

## Comenzile oaspeților înainte de pod

De la un checkout TMP deținut:

~~~powershell
./atf-setup/Setup-RemotePodman.ps1
./atf-setup/scripts/Start-Kafka.ps1 -ConfigPath ./atf-setup/config/remote-kafka.json
./atf-setup/scripts/Test-Kafka.ps1 -ConfigPath ./atf-setup/config/remote-kafka.json -InternalOnly
./atf-setup/scripts/Export-KafkaHostAccess.ps1
~~~

Start utilizează Podman API și nu necesită portul de oaspeți Kafka. InternalOnly verifică containerul CLI livrare și lasă accesibilitatea externă nedovedit. Profilul la distanță face publicitate 192.168.56.1:19092, mai degrabă decât gazdă locală invitat.

## Configurează accesul Kafka pe Windows-urile fizice

Copiați structura de conservare a dosarului de configurare sau transferați lansatorul independent exportat. Include surse/profil verificat și nu descarcă înlocuitori. În PowerShell 7.4+ deja deschis ca administrator pe gazda fizică, alegeți un formular:

~~~powershell
./atf-setup/prerequisites/Configure-KafkaHostAccess.ps1
# Alternative: the transferred standalone launcher
./Run-KafkaHostAccess.ps1
~~~

| Verificat | Comportament necesar |
|---|---|
| Prezbiterul | Refuză executarea de către oaspeți, adresa gazdă lipsă, rutele străine și ascultătorii conflictuali |
| Pod | Numai 192.168.56.1:19092 la 127.0.0.1:19092 |
| Firewall | Doar TCP la nivel local.1 de la oaspete.101, cu descriere de proprietar |
| Execuție repetată | Reutilizați o rută deținută identică; refuzați înlocuirea/adoptarea implicită |
| Chitanță | TMP host-kafka-access.json și jurnale; gazduieste PASS nu certifică metadatele oaspeților |

Nu eliminați Podman existent:8888 ruta în timp ce configurarea Kafka. Furnizarea depinde de ea. Acces refuzat necesită un proces fizic-host ridicat; nici permisiuni dosar nici control oaspete oferă această elevație.

## Acceptarea finală de la VM

~~~powershell
./atf-setup/scripts/Test-KafkaExternal.ps1
./atf-setup/Setup-RemoteKafka.ps1
./atf-setup/tests/Test-RemoteKafkaE2e.ps1
~~~

Sonda Java verifică metadatele publicitare înainte de a crea un subiect sau publicare. Clientul pinned JARs provine din imaginea Kafka selectată și sunt verificate hash. Două runde complete necesită reutilizarea brokerului, mesaje independente și poziții de producător/consumator corespunzătoare.

## Diagnosticul și limitele rămase

| Observare | Următoarea verificare |
|---|---|
| WSL2 indisponibil în VM | Folosiți traseul explicit către gazda la distanță și verificați motorul de pe gazda fizică |
| Conexiunea TCP a API-ului se deschide și apoi se resetează | Verificați serviciul Linux și destinația redirecționării API |
| Kafka funcționează intern, dar accesul extern eșuează | Verificați localhost pe gazda fizică, portproxy, IP-ul rețelei rezervate gazdei și firewallul |
| Metadatele anunță localhost | Opriți publicarea și corectați adresa anunțată de listenerul ales |
| Există deja un alt traseu | Păstrați diagnosticul și verificați explicit cine răspunde de traseu |

- Operatorul laboratorului limitează accesul la traseul TCP curent, care funcționează fără TLS și autentificare. Verificați separat conectivitatea din VM, metadatele firewallului de pe gazdă și persistența după repornire.
- [Criteriul pentru transport](../../docs/feedback/runtime/ATF_Setup_Feedback.md#setup-remote-transport-84) cere un traseu reproductibil și autentificat înainte de extinderea accesului. Păstrați disponibil traseul API existent până la validarea înlocuitorului.
