# ATF documentation practices

## At a glance

A README is a navigable contract. Its first screen explains purpose, ownership, the principal flow, verification and the next owner document.

| Question | Required content |
|---|---|
| What is this? | Purpose and produced result |
| Who owns it? | Responsibility and dependency boundaries |
| How does it flow? | A short diagram, table or schematic list |
| How is it checked? | Native selection or observable acceptance criterion |
| Where is detail? | Real links to owners and normative guides |

## House style

- Use one H1, ordered sections, progressive subsections and dash bullets.
- Use semantic Markdown; avoid page fonts, inline styles and presentation HTML.
- Keep normal prose short; use details for long rationale, examples and secondary tables.
- Type every fence and keep commands, identifiers and published artifact bytes exact.
- Keep each documentation navigation group, including its index, within eight immediate entries.

## Language

The [branch policy](../../../config/atf-governance-policy.json) declares the language of this edition. The `main` branch uses English. The `main_RO` branch uses Romanian.

- Translate visible prose and diagram labels. Keep API names, code, literal fixtures and recorded provenance exact.

- Preserve relative paths, anchor identifiers, code, commands and topology. Run the pair check after recording both commits.

<details>
<summary><strong>Check both branch editions</strong></summary>

~~~powershell
node config/verify-documentation-editions.mjs main main_RO
~~~

</details>

## Diagrams and tables

- A diagram answers one question and identifies whether edges mean data flow, lifecycle or dependencies.
- Label each edge with its relationship; use short nodes and readable native Mermaid settings.
- Place a collapsible legend immediately after the diagram, followed by source references.
- Keep each legend bullet within two sentences and 50 visible words. Keep quick-scan paragraphs within three sentences.
- Use tables for genuinely parallel mappings. Separate different responsibility or evidence scopes.
- A diagram cannot replace the actual source, runtime evidence or an independently checked expectation.

## Locations and ownership

| Information | Owner |
|---|---|
| Project entry | Root README and docs index |
| Stable contract | The relevant module/package or thematic owner guide |
| Runtime settings | config/ |
| Published pairs and provenance | lib/ |
| Work rules | docs/execution/ATF_Workspace_Rules.md |
| Run logs, screenshots and release verification notes | Owned external evidence directory |

## Choose the document by its owner

| Reader's question | Put the answer here |
|---|---|
| Which component or suite should I run? | Module README with its entry points and evidence limits. |
| Why did this package accept or refuse an observation? | Package README beside the owning code. Link the first implementation and the native test that observes the boundary. |
| How do several modules or tools cooperate? | Thematic project guide. Keep detailed mappings with their owners and link them from the guide. |
| What does the local LangGraph pilot retrieve or admit? | Review runbook beside the pilot code, with the selected context policy and links to the graph and native verifier. |

Use the [LIVE atlas](../../../atf-test-eventuate/src/main/java/atf/eventuate/live/README.md) as the J2 example. A module links the owner; a package guide explains one responsibility, its failure boundary and the starting proof.

## Feedback maintenance

- Keep only an unresolved gap, owner, impact and falsifiable closure criterion.
- Remove resolved TODO text after its contract and regression are discoverable at the owner.
- Do not turn feedback into a result journal or copy another project's backlog.
- Preserve original historical evidence and distinguish it from current source acceptance.

<a id="review"></a>

## Review

| Review pass | Evidence |
|---|---|
| Fidelity and ownership | Compare the claim with live source, effective POM and the independent expectations in tests. |
| Navigation and readability | Follow relative links and stable anchors. Inspect the first screen and rendered diagram, then open its legend. |
| Verifiability | Run the [native gates](../../../atf-tests/README.md#choose-the-gate-by-change) in TMP and retain the original output. |

Score fidelity, ownership, navigation, readability and verifiability on 20 points each. Ground deductions in observed gaps and retain the result with the review evidence.
