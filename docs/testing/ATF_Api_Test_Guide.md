# Adding an Eventuate API test

## At a glance

Define the application expectation first, then choose an explicit transport profile. A route fixture and the expected value must remain independently authored.

## Procedure

1. Compose the API client with a finite MOCK plan or explicit LIVE executor.
2. Preserve one mutation dispatch and a bounded read policy.
3. Capture completed or terminal HTTP facts through the invocation collector.
4. Compare the full result with the application contract using recorded assertions.
5. Verify the nominal, rejected/absent response and original-cause paths.
6. Add the component to the finite suite and inspect its report after closure.

## Ownership

[EventuateApiClient](../../atf-test-eventuate/src/main/java/atf/eventuate/api/EventuateApiClient.java) owns composition; Core owns transport execution. [Validation](../../atf-validation/README.md) supplies reusable contract mechanisms without taking ownership of Eventuate business rules.

## Verification

Run the selected class individually and through its suite in TMP. Keep fixture provenance explicit and do not fabricate HTTP evidence for a legitimate non-HTTP component.
