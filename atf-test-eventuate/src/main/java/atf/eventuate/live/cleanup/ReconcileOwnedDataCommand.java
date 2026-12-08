package atf.eventuate.live.cleanup;

import atf.eventuate.live.LiveSettings;
import atf.eventuate.publication.RunAudit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;

/** Operator entry point: retain original FAIL and issue a separate cleanup receipt in fresh private output. */
public final class ReconcileOwnedDataCommand {
    private ReconcileOwnedDataCommand() { }
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Expected original run and fresh output");
        Path original = Path.of(args[0]).toRealPath(), output = Path.of(args[1]).toAbsolutePath().normalize();
        if (Files.exists(output) || output.startsWith(original)) throw new IllegalArgumentException("Fresh external reconciliation output required");
        Files.createDirectories(output);
        var result = new LinkedHashMap<String, Object>(); result.put("source", "EXPLICIT_OWNED_DATA_RECONCILIATION");
        result.put("originalNativeVerdict", "FAIL"); result.put("applicationAcceptance", "UNCHANGED"); result.put("businessPosts", 0);
        Throwable primary = null;
        try {
            var evidence = OriginalCleanupEvidence.read(original);
            result.put("originalRunId", evidence.runId()); result.put("originalHtmlSha256", evidence.originalHtmlSha256());
            result.put("originalOwnership", evidence.ownership());
            String password = System.getenv("ATF_EVENTUATE_CLEANUP_PASSWORD");
            if (password == null || password.isBlank()) throw new IllegalStateException("Explicit cleanup credential required");
            var cleanup = OwnedDataReconciliation.reconcile(LiveSettings.load(), evidence.ownership(), "atf_cleanup", password,
                    snapshot -> result.put("sqlWitness", snapshot));
            result.put("cleanup", cleanup); result.put("status", cleanup.clean() ? "CLEAN" : "UNCERTAIN");
            if (!cleanup.clean()) throw new IllegalStateException("Owned reconciliation remains uncertain");
        } catch (Exception | Error failure) { primary = failure; result.putIfAbsent("status", "FAILED"); result.put("failure", failure.toString()); throw failure; }
        finally {
            try { RunAudit.json().writerWithDefaultPrettyPrinter().writeValue(output.resolve("reconciliation.json").toFile(), result); }
            catch (Exception secondary) { if (primary == null) throw secondary; if (secondary != primary) primary.addSuppressed(secondary); }
        }
    }
}
