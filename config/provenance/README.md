# Source-import provenance

## At a glance

[platform-provenance.json](platform-provenance.json) retains the original source-import record, byte-for-byte. Its recorded paths remain relative to the project root, even though the record is stored here.

## Meaning and verification

- The base commit and old per-file hashes identify the imported snapshot.
- Several old source modules have since become published libraries; missing old paths do not define today's reactor or an accepted current source set.
- [Library provenance](../../lib/library-provenance.json) binds this historical file by SHA-256 and separately identifies the current physical pairs.
- Native governance checks the current POM, actual library identity, local ownership and the preserved archive hash.

## Maintenance

Do not refresh historical hashes to make current source changes pass. Evolve authored code through current policy and keep old import facts as history; move or retire the record only with explicit provenance and reader changes.

## Historical test-change controls

[Original YAML controls](test-change-controls.yaml) retain their original IDs, bases, reasons and expiry. They are historical records, rather than eligible authorization for the current review base. The manifest retains their archive hash and the original Markdown hash.

The [current registry](../../docs/governance/ATF_Test_Changes_Baseline.md) and owner feedback hold present controls. [Historical source recovery](../../docs/feedback/quality/ATF_Documentation_Feedback.md#j2-gov-provenance) remains open for two original source objects; an archive checksum alone does not close it.
