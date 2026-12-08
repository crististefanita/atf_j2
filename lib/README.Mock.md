# Mock HTTP Transporturi

## Pe scurt

`atf-mock` înlocuiește portul `ApiTransport` de bază cu un catalog de răspuns local. Utilizați-l pentru componente și contracte offline, cu intrări controlate și o rezervă explicită.

## Exemplu minim

`mock.yaml` în directorul de lucru:

```yaml
mock:
  routes:
    - {method: GET, path: /health, status: 200, body: '{"status":"ready"}'}
  fallback: {status: 500, body: '{}'}
```

Fragment în interiorul unei metode; transportul rămâne offline:

```java
import atf.core.http.request.ApiRequest;
import atf.mock.AtfMockTransport;
import java.nio.file.Path;

var mock = AtfMockTransport.fromConfiguration(Path.of("mock.yaml"));
var response = mock.send(ApiRequest.of("GET", "/health"),
        "https://offline.test/health", "none").join();
```

`response.status()` este `200`; o cerere fără o rută de potrivire primește `500` Retragere. Testul compară independent răspunsul cu rezultatul așteptat.

## Catalog și potrivire

| Nevoie | API sau contract |
|---|---|
| Catalog Explicit YAML | `AtfMockTransport.fromConfiguration(Path)` |
| Configurare proiect | `fromProjectConfiguration()`: `atf.mock.config` > `ATF_MOCK_CONFIG` > `atf-mock.yaml/yml` |
| Condiții de cerere | Metoda, calea, profilul aut, interogarea, antetele necesare, și corpul așteptat în `MockRoute` |
| Organism solicitant | Implicit `json` modul negativ MIME sondă `wrong-content-type`; potrivire numerică fără conversie prin `double` |
| Valori repetate de interogare | `ApiQueryParameters`; include valorile necesare cu multiplicare |

- Fără configurare, `fromProjectConfiguration()` utilizează dispozitivul `defaults()` ; catalogul de aplicații rămâne local.
- Durata pe o rută este metadatele de răspuns, nu o întârziere reală simulată.
- O sondă mulată verifică integrarea; acceptarea serviciului real, brokerului sau dispozitivului rămâne separată.

---

Record Mock constatări împotriva coordonatei Maven, versiune, și JAR/POM hashes. Păstrați intenția de fixare și comportamentul consumatorilor cu modulul J1 afectat.

<a id="shared-library-source"></a>

> **Bibliografie sursă:** [Mock · ATF J0](https://github.com/crististefanita/atf_j0/blob/main/lib/README.Mock.md).
> Acest proiect POM, proveniență și teste definesc versiunea consumată și acceptarea locală.
