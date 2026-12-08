# Validation — stable contracts and new findings

## At a glance

[Validation](../../../atf-validation/README.md) owns semantic rules and verdicts. Invalid/absent/null distinctions, typed container comparison and media-type classification are implemented contracts, rather than open implementation TODOs.

| Responsibility | Owner |
|---|---|
| Rules, strict/warning and full-value comparison | Validation |
| Neutral HTTP/JSON and media-type vocabulary | Core |
| Publication without reevaluation | Neutral Validation port and consumer adapter |
| Generic rendering and native report regressions | J0 Reporting |

A new criterion needs a public counterexample, impact, owner and independent closure proof. Keep business schemas in their consumer and stable behavior in the module guide; avoid duplicating producer renderer work here.
