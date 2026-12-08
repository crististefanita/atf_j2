package atf.eventuate.publication;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Whitelisted public derivative. Full XML, configuration and private captured facts stay in staging. */
public final class PublicDossier {
    public record FileIdentity(String path, String sha256) { }
    public record NativeIdentity(String className, String method, String status) { }
    public record Receipt(int schemaVersion, RunIdentity run, PublicationGate.Result verdict,
                          List<NativeIdentity> tests, List<FileIdentity> nativeXml, FileIdentity html) { }
    private PublicDossier() { }
    public static Receipt publish(Path privateReceipt, List<Path> nativeXml, Path destination, PublicationGate.Result verdict) throws Exception {
        if (!verdict.accepted()) throw new IllegalStateException("Unqualified evidence cannot be published");
        if (Files.exists(destination)) throw new IllegalArgumentException("Fresh public output required");
        var original = RunAudit.json().readValue(privateReceipt.toFile(), RunAudit.Receipt.class);
        Path html = PublicationGate.originalHtml(privateReceipt, original);
        if (!original.run().equals(verdict.binding().run()) || !RunAudit.digest(privateReceipt).equals(verdict.binding().receiptSha256())
                || !RunAudit.digest(html).equals(verdict.binding().htmlSha256()))
            throw new IllegalStateException("Qualified input changed before publication");
        if (!PublicationGate.htmlPrivacySafe(Files.readString(html)))
            throw new IllegalStateException("Private report metadata cannot be published");
        var identities = new java.util.ArrayList<FileIdentity>();
        for (var file : nativeXml) identities.add(new FileIdentity(file.getFileName().toString(), RunAudit.digest(file)));
        var actualHashes = new java.util.LinkedHashMap<String, String>();
        for (var file : identities) if (actualHashes.put(file.path(), file.sha256()) != null)
            throw new IllegalArgumentException("Ambiguous native file population");
        if (!actualHashes.equals(verdict.binding().nativeXml())) throw new IllegalStateException("Native inputs changed before publication");
        var tests = original.invocations().stream().map(value -> new NativeIdentity(value.className(), value.method(), value.status())).toList();
        var receipt = new Receipt(1, original.run(), verdict, tests, List.copyOf(identities), new FileIdentity("report.html", RunAudit.digest(html)));
        Files.createDirectory(destination);
        Files.copy(html, destination.resolve("report.html"));
        RunAudit.json().writerWithDefaultPrettyPrinter().writeValue(destination.resolve("receipt.json").toFile(), receipt);
        verify(destination, receipt);
        return receipt;
    }
    public static void verify(Path directory, Receipt expected) throws Exception {
        Path manifest = directory.resolve("receipt.json"), html = directory.resolve("report.html");
        if (!Files.isRegularFile(manifest, java.nio.file.LinkOption.NOFOLLOW_LINKS) || Files.size(manifest) > 1024 * 1024
                || !Files.isRegularFile(html, java.nio.file.LinkOption.NOFOLLOW_LINKS) || Files.size(html) > 64L * 1024 * 1024)
            throw new IllegalArgumentException("Public files are missing or exceed their bounds");
        var actual = RunAudit.json().readValue(manifest.toFile(), Receipt.class);
        if (!expected.equals(actual) || !RunAudit.digest(html).equals(expected.html().sha256())
                || !PublicationGate.htmlPrivacySafe(Files.readString(html)))
            throw new IllegalStateException("Published bytes, identity or privacy differ from the qualified dossier");
    }
}
