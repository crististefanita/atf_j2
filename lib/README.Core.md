# Central

## Pe scurt

`atf-core` oferă vocabularul și mecanismele reutilizabile ale ATF. Utilizați-l pentru a compune adaptoare și execuții, păstrând în același timp normele de aplicare în consumator.

| Nevoie | Începând cu API |
|---|---|
| HTTP cereri, răspunsuri și execuție | `ApiRequest`, `ApiResponse`, `ApiTransport`, `ApiExecutor` |
| Configurare capturată pentru o cursă | `AtfConfiguration`, `ApiSettingsSnapshot`, `AtfRuntimeSnapshot` |
| Doar JSON și o reacție de date sensibile | `JsonDocuments`, `SensitiveDataRedactor` |
| Eliberarea resurselor în ordine inversă | `CleanupRegistry` |
| Sincronizarea selectivă cu verificarea de la momentul inițial | `AtfPromotionManifest`, `AtfPromotionGuard` |

<a id="selected-publication"></a>
## Publicare selectată

| Proprietate | Valoare selectată |
|---|---|
| Coordonare | `atf.api:atf-core:1.0.0-c6` |
| Pereche fizică | [JAR](atf-core-1.0.0-c6.jar) · [POM](atf-core-1.0.0-c6.pom) |
| Calificarea nativă a producătorului | Teste 313 ; suite 52 ; defectiuni 0 /eroare/scufundare |

Un consumator binar fără sursă și o reconstrucție a producției au fost verificate separat. Dovezile califică publicarea Core; fiecare proiect verifică integrarea sa. Immutable Console c3 și Mock m3 POMs păstrează Core c5, cu substituție c5→c6 admisă numai de profilul explicit de compatibilitate.

<details>
<summary>Identitate — Hașee de publicare centrale c6</summary>

```text
JAR SHA-256: 77918aeb75acf938f081933d3511ac7a907919eb22b45c083cd8003f8968c9e6
POM SHA-256: 8d6b8be24d9be7992f649a30041e3d66bc49d0e0ab869e856cb7131390f109ba
```

</details>

## Exemplu minim

Fragment în interiorul unei metode care poate propaga `IOException`; construiește datele fără a trimite o cerere:

```java
import atf.core.http.request.ApiRequest;
import atf.core.http.request.ApiUrlBuilder;
import atf.core.json.JsonDocuments;
import java.net.URI;

var request = ApiRequest.of("GET", "/orders/42");
var url = new ApiUrlBuilder(URI.create("https://example.test/api"))
        .build(request);
var body = JsonDocuments.read("{\"total\":19.90}");
var total = body.path("total").decimalValue();
```

`url` este `https://example.test/api/orders/42`. `JsonDocuments` respinge tastele duplicate și conținutul de urmărire după document; numerele zecimale nu sunt convertite prin `double`.

## Utilizare în ATF

- Injectați un `ApiTransport` în `ApiExecutor`; selectați transportul real sau simulat în mod explicit în timpul compoziției.
- `HttpClientTransport` și `UrlConnectionTransport` propagați anularea operațiunii deținute; retragerea include organismul în termenul limită. Anularea nu se dovedește a fi rollback sau autoriza reluarea.
- Reutilizați instantaneu de configurare a alerga; oracolul, aserțiuni, și verdictul de afaceri aparțin consumatorului.
- Păstrați modelul original pentru comparație; aplicați limite de redactare și previzualizare atunci când publicați diagnostice.
- Corul expune porturi neutre; [Consolă](README.Console.md), [MockCity in New York USA](README.Mock.md), și [Raportare](README.Reporting.md) au roluri distincte.

Central/API/module discovery verifică cel mai apropiat director și copilul config înainte de a merge în sus; rădăcină fișiere și suprascrie explicit păstrează prioritate.

---

Înregistrați constatările centrale împotriva coordonatei Maven, versiune, și JAR/POM hashes. Ghidul local descrie contractul consumat; proveniența identifică octeți inspectați.

<a id="shared-library-source"></a>

> **Bibliografie sursă:** [Central · ATF J0](https://github.com/crististefanita/atf_j0/blob/main/lib/README.Core.md).
> Acest proiect POM, proveniență și teste definesc versiunea consumată și acceptarea locală.
