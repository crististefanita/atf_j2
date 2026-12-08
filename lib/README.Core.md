# Core — shared contracts and mechanisms

## At a glance

`atf-core` provides ATF's reusable vocabulary and mechanisms. Use it to compose adapters and executions while keeping application rules in the consumer.

| Need | Starting API |
|---|---|
| HTTP requests, responses, and execution | `ApiRequest`, `ApiResponse`, `ApiTransport`, `ApiExecutor` |
| Configuration captured for a run | `AtfConfiguration`, `ApiSettingsSnapshot`, `AtfRuntimeSnapshot` |
| Strict JSON and sensitive-data redaction | `JsonDocuments`, `SensitiveDataRedactor` |
| Releasing resources in reverse order | `CleanupRegistry` |
| Selective synchronization with baseline verification | `AtfPromotionManifest`, `AtfPromotionGuard` |

<a id="selected-publication"></a>
## Selected publication

| Property | Selected value |
|---|---|
| Coordinate | `atf.api:atf-core:1.0.0-c6` |
| Physical pair | [JAR](atf-core-1.0.0-c6.jar) · [POM](atf-core-1.0.0-c6.pom) |
| Producer native qualification | 313 tests; 52 suites; 0 failures/errors/skipped |

A source-free binary consumer and a production rebuild were verified separately. The evidence qualifies the Core publication; each project verifies its integration. Immutable Console c3 and Mock m3 POMs retain Core c5, with c5→c6 substitution admitted only by the explicit compatibility profile.

<details>
<summary>Identity — Core c6 publication hashes</summary>

```text
JAR SHA-256: 77918aeb75acf938f081933d3511ac7a907919eb22b45c083cd8003f8968c9e6
POM SHA-256: 8d6b8be24d9be7992f649a30041e3d66bc49d0e0ab869e856cb7131390f109ba
```

</details>

## Minimal example

Snippet inside a method that may propagate `IOException`; it constructs the data without sending a request:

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

`url` is `https://example.test/api/orders/42`. `JsonDocuments` rejects duplicate keys and trailing content after the document; decimal numbers are not converted through `double`.

## Use in ATF

- Inject an `ApiTransport` into `ApiExecutor`; select the real or mock transport explicitly during composition.
- `HttpClientTransport` and `UrlConnectionTransport` propagate cancellation to the owned operation; the fallback includes the body in the deadline. Cancellation does not prove rollback or authorize replay.
- Reuse the run's configuration snapshot; the oracle, assertions, and business verdict belong to the consumer.
- Keep the original model for comparison; apply redaction and preview limits when publishing diagnostics.
- Core exposes neutral ports; [Console](README.Console.md), [Mock](README.Mock.md), and [Reporting](README.Reporting.md) have distinct roles.

Core/API/module discovery checks the nearest directory and its config child before walking upward; root files and explicit overrides retain priority.

---

Record Core findings against its Maven coordinate, version, and JAR/POM hashes. The local guide describes the consumed contract; provenance identifies the inspected bytes.

<a id="shared-library-source"></a>

> **Library source:** [Core · ATF J0](https://github.com/crististefanita/atf_j0/blob/main/lib/README.Core.md).
> This project’s POM, provenance and tests define the consumed version and local acceptance.
