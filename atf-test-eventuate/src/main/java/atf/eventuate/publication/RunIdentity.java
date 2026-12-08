package atf.eventuate.publication;

import java.util.UUID;

/** Nonsecret pre-dispatch identity shared by Surefire properties, captured facts and the HTML. */
public record RunIdentity(String runId, String revision, String sourceSha256, String selection, String profileSha256, String renderer) {
    public RunIdentity {
        if (runId == null || !runId.matches("[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}"))
            throw new IllegalArgumentException("Canonical run UUID required");
        if (!java.util.Set.of("EXTENT", "FALLBACK").contains(renderer)) throw new IllegalArgumentException("Explicit renderer required");
        for (String value : java.util.List.of(revision, sourceSha256, selection, profileSha256))
            if (value.isBlank()) throw new IllegalArgumentException("Nonempty run identity required");
    }
    public static RunIdentity load(String renderer) {
        return new RunIdentity(System.getProperty("atf.eventuate.run.id", UUID.randomUUID().toString()),
                property("revision"), property("source.sha256"), property("selection"), property("profile.sha256"), renderer);
    }
    private static String property(String name) { return System.getProperty("atf.eventuate." + name, "UNQUALIFIED"); }
    public boolean qualified() {
        return revision.matches("[a-f0-9]{40}") && sourceSha256.matches("[a-f0-9]{64}")
                && profileSha256.matches("[a-f0-9]{64}") && !selection.equals("UNQUALIFIED");
    }
    public String marker() { return "atf-run-" + runId; }
}
