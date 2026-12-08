# Setarea proprietății și limitele de laborator

## Pe scurt

Configurarea oferă rețete explicite PowerShell . Maven validează contractele sursă și nu prevede niciodată un broker sau aplicație implicit.

| Suprafață | Contract |
|---|---|
| Motor local/remote | Conexiunea explicită și identitatea proprie a resurselor |
| KafkaCity in Germany | Rețetă fixă, pregătire și sondă corelată producător/consumator |
| Eventuate | Doar pentru baze de date separate și pentru aplicații |
| Chitanțe | Etape reale executate, eșec original și limitele NOT_RUN |

## Gazda fizică și oaspete

Oaspetele poate acționa ca un client de la distanță Podman în timp ce gazda fizică deține motorul. Doar gazda API și Kafka de expediere sunt rute diferite; loopback oaspete nu este gazda fizică.

[Configurare la distanță](../../atf-setup/prerequisites/README_Remote_Host.md) deține aceste etape. Profilul activ deține obiective exacte și așteptări firewall.

## Politica în domeniul resurselor

- Admiterea memoriei utilizează bugetul disponibil al motorului; nu evacuează alte locuri de muncă.
- Repetați pornirea verifica identitatea și configurația înainte de reutilizare.
- Un eveniment sintetic de succes sau SELECT este diferit de serviciul/CDC/saga acceptare.
- Host repornirea durabilității și gestionarea eșecului de primire reține [criterii deschise](../feedback/runtime/ATF_Setup_Feedback.md)separat .
