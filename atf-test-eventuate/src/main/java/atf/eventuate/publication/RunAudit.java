package atf.eventuate.publication;

import atf.eventuate.evidence.EventuateEvidence;
import atf.eventuate.reporting.PhaseEvidence;
import atf.eventuate.live.cleanup.CleanupSnapshot;
import atf.eventuate.live.readiness.LiveReadiness;
import atf.eventuate.live.kafka.KafkaEvidence;
import atf.eventuate.live.sql.LiveSqlSnapshot;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Private captured receipt, published only after the actual renderer closes. No operation is re-executed. */
public final class RunAudit {
    public record Invocation(String className, String method, String title, String status, String profile,
            String httpSource, int customerPosts, int orderPosts, List<HttpFact> http, List<String> assertions, List<LiveReadiness.Snapshot> readiness,
            List<CleanupSnapshot> cleanup, List<LiveSqlSnapshot> sql, List<KafkaEvidence> kafka) { }
    public record HttpFact(String method, String path, String source, int status, String body, String requestBody) { }
    public record Receipt(int schemaVersion, RunIdentity run, String html, String htmlSha256, List<Invocation> invocations) { }
    private final RunIdentity identity;
    private final List<Invocation> invocations = new ArrayList<>();
    public RunAudit(String renderer) { identity = RunIdentity.load(renderer); }
    public RunIdentity identity() { return identity; }
    public void capture(String type, String method, String title, String status, List<PhaseEvidence> phases, EventuateEvidence evidence) {
        var assertions = phases.stream().flatMap(phase -> phase.checks().stream()).map(atf.reporting.contract.AtfAssertion::name).toList();
        var http = evidence.entries().stream().map(entry -> new HttpFact(entry.request().method(), entry.request().path(),
                entry.provenance().name(), entry.response().map(response -> response.status()).orElse(0),
                entry.response().map(response -> response.body()).orElse(""), entry.request().bodyText())).toList();
        int customers = (int) http.stream().filter(value -> value.method().equals("POST") && value.path().equals("/customers")).count();
        int orders = (int) http.stream().filter(value -> value.method().equals("POST") && value.path().equals("/orders")).count();
        invocations.add(new Invocation(type, method, title, status, evidence.profile().name(), evidence.source(), customers, orders, http, assertions,
                evidence.readiness(), evidence.cleanup(), evidence.liveSql("TEST BODY"), evidence.kafka("TEST BODY")));
    }
    public void complete(Path html) {
        try {
            var receipt = new Receipt(1, identity, html.getFileName().toString(), digest(html), List.copyOf(invocations));
            json().writerWithDefaultPrettyPrinter().writeValue(sidecar(html).toFile(), receipt);
        } catch (java.io.IOException failure) { throw new java.io.UncheckedIOException("Run audit receipt was not published", failure); }
    }
    public static Path sidecar(Path html) { return html.resolveSibling(html.getFileName() + ".run.json"); }
    public static String digest(Path file) throws java.io.IOException {
        try {
            var hash = java.security.MessageDigest.getInstance("SHA-256");
            try (var input = Files.newInputStream(file)) {
                byte[] buffer = new byte[65536];
                for (int count; (count = input.read(buffer)) != -1;) hash.update(buffer, 0, count);
            }
            return java.util.HexFormat.of().formatHex(hash.digest());
        } catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }
    public static ObjectMapper json() {
        return new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .enable(com.fasterxml.jackson.core.JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                .disable(com.fasterxml.jackson.databind.DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                .disable(com.fasterxml.jackson.databind.MapperFeature.ALLOW_COERCION_OF_SCALARS)
                .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DURATIONS_AS_TIMESTAMPS);
    }
}
