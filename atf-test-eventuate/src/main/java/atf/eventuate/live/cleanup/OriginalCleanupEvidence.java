package atf.eventuate.live.cleanup;

import atf.eventuate.publication.*;
import atf.eventuate.review.CapturedEvidenceReview;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/** Admission for an explicit post-failure cleanup; original execution evidence is read only. */
public record OriginalCleanupEvidence(String runId, String originalHtmlSha256, OwnedData.Snapshot ownership) {
    public static OriginalCleanupEvidence read(Path directory) throws Exception {
        var json = RunAudit.json();
        var run = json.readValue(directory.resolve("run.json").toFile(), RunIdentity.class);
        var execution = json.readTree(directory.resolve("execution.json").toFile());
        if (!run.qualified() || !execution.path("runId").asText().equals(run.runId()) || execution.path("exitCode").asInt(0) == 0
                || !execution.path("sourceStable").asBoolean(false)) throw new IllegalArgumentException("Original failed native run required");
        if (!RunAudit.digest(directory.resolve("source-inputs.json")).equals(run.sourceSha256())
                || !RunAudit.digest(directory.resolve("profile.json")).equals(run.profileSha256()))
            throw new IllegalArgumentException("Original source/profile identity differs");
        java.util.List<Path> sidecars;
        try (var files = Files.list(directory.resolve("reports"))) { sidecars = files.filter(p -> p.toString().endsWith(".run.json")).toList(); }
        if (sidecars.size() != 1 || Files.size(sidecars.getFirst()) > 64L * 1024 * 1024) throw new IllegalArgumentException("One bounded original receipt required");
        var receipt = json.readTree(sidecars.getFirst().toFile());
        if (!json.treeToValue(receipt.path("run"), RunIdentity.class).equals(run) || receipt.path("invocations").size() != 1)
            throw new IllegalArgumentException("Exact individual invocation required");
        var invocation = receipt.path("invocations").get(0);
        String type = invocation.path("className").asText(), method = invocation.path("method").asText();
        if (!type.matches("[A-Za-z_$][A-Za-z0-9_$]*(?:\\.[A-Za-z_$][A-Za-z0-9_$]*)+")
                || !type.equals(run.selection()) || !invocation.path("status").asText().equals("FAIL")
                || !invocation.path("profile").asText().equals("LIVE_E2E") || !invocation.path("httpSource").asText().equals("LIVE_HTTP"))
            throw new IllegalArgumentException("Synthetic or nonfailed input cannot authorize business cleanup");
        var nativeResult = CapturedEvidenceReview.nativeXml(directory.resolve("native/TEST-" + type + ".xml"));
        if (!nativeResult.findings().isEmpty() || nativeResult.failures() != 1
                || !nativeResult.observed().equals(java.util.List.of(new CapturedEvidenceReview.Case(type, method)))
                || PublicationGate.properties(run).entrySet().stream().anyMatch(e -> !e.getValue().equals(nativeResult.properties().get(e.getKey()))))
            throw new IllegalArgumentException("Original native failure or run identity differs");
        String filename = receipt.path("html").asText(), hash = receipt.path("htmlSha256").asText();
        if (!filename.matches("[A-Za-z0-9_.-]+\\.html")) throw new IllegalArgumentException("Original HTML basename required");
        Path html = directory.resolve("reports").resolve(filename);
        if (Files.size(html) > 64L * 1024 * 1024 || !RunAudit.digest(html).equals(hash)) throw new IllegalArgumentException("Original HTML identity differs");
        var readiness = invocation.path("readiness");
        if (readiness.size() != 1 || !Set.of("REAL_EVENTUATE_APPLICATION", "REAL_APPLICATION_CONTROLLED_FAILURE")
                .contains(readiness.get(0).path("source").asText())
                || !json.treeToValue(readiness.get(0), atf.eventuate.live.readiness.LiveReadiness.Snapshot.class).ready())
            throw new IllegalArgumentException("Qualified real preconditions required");
        OwnedData.Snapshot ownership = null;
        for (var cleanup : invocation.path("cleanup")) if (cleanup.hasNonNull("ownership"))
            ownership = json.treeToValue(cleanup.path("ownership"), OwnedData.Snapshot.class);
        if (ownership == null) throw new IllegalArgumentException("Captured owned ledger required; HTML is not a substitute for execution facts");
        if (ownership.customerAttempted()) {
            var requests = new java.util.ArrayList<com.fasterxml.jackson.databind.JsonNode>();
            for (var http : invocation.path("http")) if (http.path("method").asText().equals("POST") && http.path("path").asText().equals("/customers")) requests.add(http);
            if (requests.size() != 1 || !json.readTree(requests.getFirst().path("requestBody").asText()).path("name").asText().equals(ownership.marker()))
                throw new IllegalArgumentException("Owned marker differs from the original captured request");
        }
        if (ownership.customerAttempted() != (invocation.path("customerPosts").asInt() == 1)
                || ownership.orderAttempted() != (invocation.path("orderPosts").asInt() == 1))
            throw new IllegalArgumentException("Captured dispatch population differs from owned ledger");
        return new OriginalCleanupEvidence(run.runId(), hash, ownership);
    }
}
