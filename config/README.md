# J2 configuration

## At a glance

Runtime settings and governance policy live here. Current binary identity stays beside the JAR/POM pairs in [lib](../lib/README.md); historical source identity has its own [provenance owner](provenance/README.md).

| Entry | Responsibility |
|---|---|
| [atf.yaml](atf.yaml) | API, Validation, Console and report settings discovered from the root or a module |
| [Governance policy](atf-governance-policy.json) | English documentation edition and native policy selection |
| [Tooling](atf-governance-tools) | Pinned shared Node tooling, loader and provenance |
| [Historical provenance](provenance/README.md) | Source-import identity and retired test-change controls |

## Discovery and output

Core and Reporting search the nearest directory and its config child before walking upward. Explicit overrides retain priority. Native acceptance tests discovery from all five modules and the root.

The report setting outputDirectoryBase selects project, preserving the workspace artifacts/reports directory after the YAML move. The default configuration-relative behavior is different. Assertions retain 240 characters and body previews 12,000; comparison still uses complete values before preview.

- The legacy modules API/reporting/UI capability keys in the YAML are not the Maven reactor inventory and do not install a browser module.
- Eventuate LIVE endpoints, credentials and opt-in belong to its own settings and [Setup recipe](../atf-setup/README_Eventuate.md).
