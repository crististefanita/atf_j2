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

- Translate visible prose and diagram labels. Keep API names, code, literal fixtures and recorded provenance exact. Preserve original evidence bytes when translating the surrounding guide.

- Preserve relative paths, anchor identifiers, code, commands and topology. Run the pair check after recording both commits.

<details>
<summary><strong>Check both branch editions</strong></summary>

~~~powershell
node config/verify-documentation-editions.mjs main main_RO
~~~

</details>

## Diagrams and tables

- Give each diagram one question and a title the reader can understand on its own.
- Use short node labels and label each relationship with a verb. A legend explains what passes along the arrows and which owner controls the boundary.
- Place one collapsed legend directly below the diagram, followed by references to the source owner and verification.
- Keep each legend bullet within two sentences and 50 visible words. Keep quick-scan paragraphs within three sentences.
- Use a table for parallel mappings and separate responsibility, execution and evidence scopes.

<a id="diagram-orientation"></a>

### Choose the reading direction

| Question | Preferred form |
|---|---|
| Which modules cooperate, or how does evidence flow? | `flowchart LR` with one main path and short local branches |
| In what order do participants interact? | `sequenceDiagram` with the essential participants |
| Which states and transitions are possible? | `stateDiagram-v2` for the states and conditions the reader needs |
| Which stable types form the interface? | `classDiagram` for public ports and models |

J2's current Markdown governance expects `flowchart LR` at the top level. Compare it with a `TB` draft when the question is about layers or ownership boundaries. A local `direction TB` inside an `LR` chart can keep a compact group readable.

- Choose a vertical layout for a group only when it represents levels or boundaries and makes crossings, path lengths or wrapping easier to follow.
- Keep each level short. In the legend, explain the relationship between levels and identify the owner of the crossing.
- Compare both rendered editions at the target reading width. Check labels, crossings and legend placement because the Romanian text can need more space.
- Keep the approved orientation when it already serves the question. Verify that every arrow still matches the source after a layout change.

J0 documentation practices (`docs/practices/README_Atf_DocumentationBestPractices.md`) describe the exception. [J2 diagram governance](../../../atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationDiagramGovernanceTest.java) checks the source form, edge labels and adjacent legend.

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
