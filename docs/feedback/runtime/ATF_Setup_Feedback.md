# Configurare

## Pe scurt

Kafka de la distanță și sonda sa externă Java au dovezi istorice individuale/cu două runde. [Configurare](../../../atf-setup/README.md) deține contractul reutilizabil; noua execuție are nevoie de chitanțe noi. Aceste criterii deschise nu au demonstrat că furnizarea lipsea.

<a id="setup-primary-failure-87"></a>

## SETUP-PRIMARY-FAILURE-87

- **Priority: 84/100. Proprietar: standalone KafkaExternalProbe și ambalajul PowerShell .**
- O capcană de bootstrap necontrolată, plus destinația de primire, care este un director existent, expune AccessDeniedException din cele din urmă, înlocuind eșecul original Kafka/configurare.
- O destinație nouă păstrează KafkaException/FAIL și topicCreated= fals.
- Nu a fost executată nicio mutație de broker în acel contraexemplu.

- Execuție separată de la salvarea chitanței.
- Păstrați prima cauză și atașați erori de salvare/închidere ca secundar, păstrând stderr util atunci când nu poate fi scrisă nici o chitanță.
- Dovediți eșecuri primare-doar, secundare și simultane prin Java și PowerShell.
- Include admin / Producator / Consumator refuzuri apropiate ca contracte controlate, mai degrabă decât pretinde că au avut loc pe un broker real.

- **Closure:**
- ieșirea non-zero și ordinea corectă a cauzei rămân observabile chiar și fără o nouă chitanță.
- Noul ajutor Write-AtfEventuateReceipt nu repară acest proprietar Java mai vechi; refolosiți protocolul demonstrat fără un al doilea cadru de configurare.

<a id="setup-remote-transport-84"></a>

## SETUP-REMOTE-TRANSPORT-84

** Prioritate: 80/100. Proprietar: rețetă fizic-host și acceptarea operatorului.** Laboratorul actual API folosește neautentice TCP. Atingerea oaspeților nu certifică firewall-ul fizic/sursa de proximitate sau persistența după repornire.

Captură API serviciu și :8888 transmiterea ca rețetă de proprietate explicită cu chitanțe; reconcilierea sursei aplicate de operator înainte de adoptarea acesteia. Alege SSH sau mTLS înainte de extinderea accesului. Dovediți repornirea recuperării, a obiectivului extern/refuzului de conectare și a serviciului imposibil de contactat fără schimbarea motorului sau oprirea resurselor străine.

- **Closure:**
- ruta autorizată este reproductibilă după repornire și refuză o țintă greșită sau o autentificare necesară care lipsește înainte de operațiunile de resurse.
- Păstrați accesul API curent până când trece înlocuirea.

<a id="setup-probe-coverage-85"></a>

## SETUP-PROBE-COVERAGE-85

** Prioritate: 78/100. Proprietar: sonda Java independenta.** KafkaExternalProbe este în afara Maven seturi sursă. PowerShell Componentele sintaxe/receptoare nu își exercită toate ramurile Java.

Adăugați metadate pure, recunoaștere, identitate/poziție și contracte de primire-recepție cu o comandă explicită de compilare a dependenței cu pined-pened. Dovediți gazda/portul greșit, lipsa ack și eșecul original-plus-publicare fără un broker.

**Closure:** sonde pure și compilații explicite refuză fiecare contraexemplu; o poartă verde Maven nu este prezentată ca acoperire automată a sursei de sine stătătoare.

## SETUP-STAGE-RUNNER-86

**Priority: 76/100. Proprietar: PowerShell orchestration.** Cele trei puncte de intrare iterație de scenă duplicat, jurnale și chitanțe scris cu diferite NOT_RUN manipulare.

Extragerea unui alergător pentru planuri explicite în timp ce părăsirea configurației / selecției în fiecare punct de intrare. Instalarea, Kafka și Java de testare păstrează proprietarii lor actuali. Dovedește că nu a reușit prima etapă, mai târziu NOT_RUN și nu a reușit salvarea chitanței cu cauza originală intactă.

- **Closure:**
- local, la distanță Podman și Kafka la distanță împărtășesc protocolul, cu regresii offline și acceptare reală echivalentă.
- Nu este necesară selectarea implicită a motorului, instalarea ascunsă sau expirarea termenului mai mare.

## SETUP-HOST-RECEIPT-127

**Priority 78/100.** [Componente de configurare offline](../../../atf-setup/tests/Test-SetupComponents.ps1) detine acest cec.

| Observare | Dovezi |
|---|---|
| Lipsește-VM verificare în două directoare TMP proaspete | Procesul copilului a expirat sub bugetul de cinci secunde, iar alergătorul a returnat 124 în ambele încercări. |
| Prima încercare | Componenta a mascat timeout cu o eroare de fișier lipsă. |
| A doua încercare | Copilul a scris o chitanță FAIL cu diagnosticul corect lipsă-input, dar alergătorul încă returnat 124. |
| Invocare directă a colectorului | Ieșiți 1 și chitanța de intrare lipsă așteptată. |

Păstrați ieșirea copilului, timpul scurs și jurnalele originale înainte de a încerca să-i citiți chitanța.

**Closure:** verifica refuzul de a fi admis în lipsă și primirea în mod independent de momentul de pornire. Exercițiați o pauză controlată pentru copii și asigurați-vă că expune cauza procesului său, inclusiv atunci când o primire parțială sau absentă o însoțește. Păstrați bugetul de proces existent.
