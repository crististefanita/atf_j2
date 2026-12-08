# Validation — response contracts and decisions

## At a glance

Validation produces a decision from Core response facts and a caller-owned contract. A neutral publication port receives the evaluated rows and verdict.

| Boundary | Entry point |
|---|---|
| Response rules and schema resource lookup | [contract](src/main/java/atf/validation/contract) |
| One evaluation and strict/warning policy | [evaluation](src/main/java/atf/validation/evaluation) |
| Renderer-neutral publication | [ResponseContractReporter](src/main/java/atf/validation/publishing/ResponseContractReporter.java) |
| Evaluation of captured AI fields | [AiEvaluationEvaluator](src/main/java/atf/validation/ai/AiEvaluationEvaluator.java) |
| Consumer wiring and examples | [API testing guide](../docs/testing/ATF_Api_Test_Guide.md) |

## From response to decision

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    subgraph Boundary["Evaluate, decide, publish"]
        direction TB
        Response["Core response"] -->|supplies facts| Rules["Rule evaluation"]
        Contract["Case contract"] -->|declares expectations| Rules
        Rules -->|supplies evaluated rows| Policy["Outcome policy"]
        Policy -->|through the reporter| Port["Validation sink"]
    end
```

<details>
<summary><strong>Legend — facts, expectations and publication</strong></summary>

- The case and response provide independent inputs. Each rule uses its full-value comparison contract before display.
- The policy derives the verdict from evaluated rows. The sink presents those same rows without reevaluation.
- Validation bounds and redacts display values when recording rows. The comparison result still reflects the full input.

</details>

<details>
<summary><strong>References — implementation and controls</strong></summary>

- [Evaluator](src/main/java/atf/validation/evaluation/ValidationEvaluator.java)
- [Default policy](src/main/java/atf/validation/evaluation/DefaultValidationOutcomePolicy.java)
- [Recording-port checks](src/test/java/atf/validation/ResponseContractReporterTest.java)

</details>

## JSON and schema fidelity

| Input boundary | Interpretation | Native proof |
|---|---|---|
| Body and path presence | Distinguish invalid or absent documents, missing paths and explicit JSON null. | [Presence tests](src/test/java/atf/validation/JsonPresenceContractTest.java) |
| Scalar text and schema equality | Scalar rules compare the full scalar text and refuse containers. Schema enum/const rules compare typed JSON values. | [Scalar tests](src/test/java/atf/validation/scalar/JsonScalarEqualityContractTest.java) and [schema equality](src/main/java/atf/validation/contract/schema/JsonValueEquality.java) |
| JSON media type | Parse the type token, including supported structured suffixes and case handling. Parameters cannot supply the media type. | [Media-type tests](src/test/java/atf/validation/media/JsonMediaTypeContractTest.java) |
| Schema | Refuse unsupported capabilities, bad resources and unresolved references. | [Schema tests](src/test/java/atf/validation/JsonSchemaContractTest.java) |

[Schema capabilities](src/main/java/atf/validation/contract/schema/JsonSchemaCapabilities.java) and [typed equality](src/main/java/atf/validation/contract/schema/JsonValueEquality.java) define the implemented subset.

## Decision and audit

| Selection | Failed comparisons |
|---|---|
| Strict, the J2 default | FAIL. The publisher emits the decision before throwing when the caller requests fail-fast. |
| Explicit warning | WARNING. Failed comparisons remain visible. |
| JUnit-owned assertion policy | The caller may receive the published decision with throwOnFailure disabled and assert it independently. |

- ResponseContract refuses empty rule sets and repeated evaluation.
- An evaluation exception remains primary when publishing its diagnostic or closing the scope also fails.
- Assertions use the J2 240-character preview. Body previews have their own bound.

[Reporting consumption](../docs/reporting/ATF_Reporting_Consumer.md) owns the adapter boundary.

## Evaluate captured AI fields

[AiEvaluationEvaluator](src/main/java/atf/validation/ai/AiEvaluationEvaluator.java) consumes case-owned field expectations, observed fields and supplied invocation/source metadata. It returns field comparisons, a weighted score and hard failures, including missing required grounding. Invocation and retrieval belong to the caller.

[Pure evaluator tests](src/test/java/atf/validation/ai/AiEvaluationEvaluatorTest.java) check field policies and source-reference admission. The [LangGraph pilot](../atf-tests/src/test/review/README.md) has its own captured Eventuate evidence protocol.

## Verification

Run the selected Validation unit tests in TMP. The [Eventuate API component](../atf-test-eventuate/src/test/java/atf/eventuate/tests/component/EventuateApiContractComponentTest.java) and its [artifact checks](../atf-test-eventuate/src/test/java/atf/eventuate/tests/support/acceptance/ValidationReportAcceptance.java) own rendered consumer acceptance.

[Validation feedback](../docs/feedback/libraries/ATF_Validation_Feedback.md) accepts new public counterexamples; demonstrated fixes belong in this contract rather than a completed TODO diary.
