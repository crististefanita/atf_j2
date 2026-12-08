# J2 local LangGraph pilot

## At a glance

Use the local pilot to review a captured Eventuate MOCK run. It retrieves source citations, saves a checkpoint and resumes a read-only native evidence check in a new process.

| Owner | Responsibility |
|---|---|
| [pilot.mjs](pilot.mjs) | Graph boundary, checkpoint admission and human-review/refusal disposition |
| [review-inputs.mjs](review-inputs.mjs) | Immutable bound records and input identity |
| [source-context.mjs](source-context.mjs) | Authored-content snapshot and exact curated UTF-8 citations |
| [native-review.mjs](native-review.mjs) | Explicit J2 classpath and read-only native command |
| [pilot.test.mjs](pilot.test.mjs) | Controlled protocol tests and opt-in qualification with original evidence |

## Source context and evidence binding

| Boundary | What the pilot does |
|---|---|
| [Context policy](../../../../config/review-policy.json) | Selects three owner documents and four captured MOCK case IDs. |
| [Citation retrieval](source-context.mjs) | Uses the first local match of a query term, or the document start if there is no match. Returns bounded excerpts with line ranges and hashes. |
| [Checkpoint identity](pilot.mjs) | Binds authored input bytes and Git identity, policy/query, original evidence and the prepared verifier. |
| [Native verification](native-review.mjs) | Runs the captured-evidence reader with an explicit classpath and checks its scoped result against the process exit. |

Authored files outside the citation policy still contribute to source identity. The [review diagram](../../../../docs/governance/ATF_Evidence_Review.md#local-langgraph-review-boundary) shows how the checkpoint uses that identity on resume.

## Prepare outside the checkout

Use a Node/npm toolchain and Java 21. Qualification uses Node 24.22.3 and the exact LangGraph 1.7.7 lockfile. Install dependencies only in a fresh external runtime; Maven does not install Node packages.

~~~powershell
$runtime = Join-Path $env:TEMP 'j2-review-<unique>'
New-Item -ItemType Directory -Path $runtime
Get-ChildItem -LiteralPath 'atf-tests/src/test/review' -File | Copy-Item -Destination $runtime
npm ci --prefix $runtime --ignore-scripts --no-audit --no-fund
node --test --test-reporter=spec "$runtime/pilot.test.mjs"
~~~

Replace the placeholder with a new identifier. A toolchain exposing npm as a JavaScript entry point may invoke npm-cli.js through Node instead of a global npm command.

## Prepare original evidence

| Prepare | From |
|---|---|
| Original HTML and Surefire XML | One deterministic component or suite run in an owned TMP checkout |
| External evidence directory and bundle.json | Copy the original bytes and record relative names and SHA-256 hashes |
| Selection | Case api, convergence, message or suite. Renderer EXTENT or FALLBACK. Include the intended probe. |
| External classpath file | Complete surefire.test.class.path property from the module's original XML |

<details>
<summary><strong>Classpath and scope</strong></summary>

The adapter removes one trailing Surefire separator and rejects empty interior entries. Supply the actual classpath including the compiled test adapter. A wildcard or implicit current-directory entry changes the admission boundary.

Unsupported selectors and probes are refused. Native SQL and LIVE admission have separate verification paths.

</details>

<details>
<summary><strong>Bundle format — one original selected run</strong></summary>

~~~json
{
  "schemaVersion": 1,
  "selection": {"case": "api", "renderer": "EXTENT", "probe": "none"},
  "html": {"path": "original.html", "sha256": "<64 lowercase hex characters>"},
  "junit": [{"path": "original.xml", "sha256": "<64 lowercase hex characters>"}]
}
~~~

</details>

## Pause and resume

Use explicit paths to the prepared Java runtime, classpath, evidence and checkpoint. The checkpoint must stay outside the source checkout, evidence and runtime directories.

~~~powershell
node "$runtime/pilot.mjs" pause --root '<owned-checkout>' --runtime '<java-executable>' --classpath '<classpath-file>' --evidence '<original-bundle-directory>' --checkpoint '<external-checkpoint.json>' --query 'Eventuate native evidence'
node "$runtime/pilot.mjs" resume --root '<owned-checkout>' --runtime '<java-executable>' --classpath '<classpath-file>' --evidence '<original-bundle-directory>' --checkpoint '<external-checkpoint.json>' --query 'Eventuate native evidence'
~~~

| Observation | Meaning |
|---|---|
| PAUSED | Original citations and the complete selected input binding were saved before native verification |
| HUMAN_REVIEW | The captured native outcome and independent artifact profile agree for the declared case/probe |
| NATIVE_REFUSAL | The native verifier refused the captured bundle; the graph retains that refusal |
| Process error | Input, checkpoint, runtime or publication failed; no completed acceptance is claimed |

Changed inputs fail before native verification or retained-result reuse. The [checkpoint contract](../../../../docs/governance/ATF_Evidence_Review.md#captured-evidence-adapter-contract) covers the exact binding and recovery limits.

<a id="native-qualification"></a>

## Native qualification

Supply an external ATF_PILOT_NATIVE_CASE descriptor and require zero skips. With no descriptor, the final test skips native qualification and the controlled protocol tests still run.

| Qualification control | Required proof |
|---|---|
| Original PASS and intended native FAIL | Independent profiles agree with both original outcomes. The intended FAIL remains visible in nativeFailures. |
| Refused or changed evidence | Verification rejects it and preserves the refusal. |
| New process and repeated serial resume | The checkpoint resumes the same bound inputs and reuses the completed result. |

<details>
<summary><strong>Descriptor inputs</strong></summary>

Provide the root, Java runtime, original native arguments, expected exit, pilot arguments and fresh checkpoint locations. Retain the original bytes and source/native parity alongside the descriptor.

</details>

[Review contract and diagrams](../../../../docs/governance/ATF_Evidence_Review.md) · [Native adapter](../../../../atf-test-eventuate/src/test/java/atf/eventuate/tests/support/review/NativeReviewCommand.java)
