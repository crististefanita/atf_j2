package atf.eventuate.evidence;
import atf.core.http.response.ApiExecutionResult;
import atf.eventuate.await.OrderConvergenceSnapshot;
import java.util.List;
import java.util.ArrayList;

/** Invocation-owned captured facts; the report consumes snapshots after execution. */
public final class EventuateEvidence {
    public enum Profile { COMPONENT, LIVE_E2E }
    private final Profile profile;
    public EventuateEvidence() { this(Profile.COMPONENT); }
    public EventuateEvidence(Profile profile) { this.profile = java.util.Objects.requireNonNull(profile); }
    public Profile profile() { return profile; }
    private record LiveSqlEntry(String phase, atf.eventuate.live.sql.LiveSqlSnapshot snapshot) { }
    private record KafkaEntry(String phase, atf.eventuate.live.kafka.KafkaEvidence snapshot) { }
    private final List<LiveSqlEntry> liveSql = new ArrayList<>();
    private final List<KafkaEntry> kafka = new ArrayList<>();
    public void recordLiveSql(atf.eventuate.live.sql.LiveSqlSnapshot snapshot) { liveSql.add(new LiveSqlEntry(phase, java.util.Objects.requireNonNull(snapshot))); }
    public void recordKafka(atf.eventuate.live.kafka.KafkaEvidence snapshot) { kafka.add(new KafkaEntry(phase, java.util.Objects.requireNonNull(snapshot))); }
    public List<atf.eventuate.live.sql.LiveSqlSnapshot> liveSql(String phase) {
        return liveSql.stream().filter(entry -> entry.phase().equals(phase)).map(LiveSqlEntry::snapshot).toList();
    }
    public List<atf.eventuate.live.kafka.KafkaEvidence> kafka(String phase) {
        return kafka.stream().filter(entry -> entry.phase().equals(phase)).map(KafkaEntry::snapshot).toList();
    }
    private record Entry(String phase, EventuateExchange exchange) { }
    private record ConvergenceEntry(String phase, OrderConvergenceSnapshot snapshot) { }
    private record SqlEntry(String phase, atf.eventuate.sql.SqlEffectsSnapshot snapshot) { }
    private final List<Entry> captured = new ArrayList<>();
    private final List<ConvergenceEntry> convergences = new ArrayList<>();
    private final List<SqlEntry> sql = new ArrayList<>();
    private String phase = "TEST BODY";
    private final List<atf.eventuate.live.readiness.LiveReadiness.Snapshot> readiness = new ArrayList<>();
    private final List<atf.eventuate.live.cleanup.CleanupSnapshot> cleanup = new ArrayList<>();
    public void recordReadiness(atf.eventuate.live.readiness.LiveReadiness.Snapshot snapshot) { readiness.add(java.util.Objects.requireNonNull(snapshot)); }
    public List<atf.eventuate.live.readiness.LiveReadiness.Snapshot> readiness() { return List.copyOf(readiness); }
    public void recordCleanup(atf.eventuate.live.cleanup.CleanupSnapshot snapshot) { cleanup.add(java.util.Objects.requireNonNull(snapshot)); }
    public List<atf.eventuate.live.cleanup.CleanupSnapshot> cleanup() { return List.copyOf(cleanup); }
    public void record(EventuateExchange exchange) { captured.add(new Entry(phase, java.util.Objects.requireNonNull(exchange))); }
    public void record(ApiExecutionResult result) { record(new EventuateExchange.Completed(result)); }
    public void recordConvergence(OrderConvergenceSnapshot snapshot) {
        convergences.add(new ConvergenceEntry(phase, java.util.Objects.requireNonNull(snapshot)));
    }
    public List<OrderConvergenceSnapshot> convergences() {
        return convergences.stream().map(ConvergenceEntry::snapshot).toList();
    }
    public void recordSql(atf.eventuate.sql.SqlEffectsSnapshot snapshot) {
        sql.add(new SqlEntry(phase, java.util.Objects.requireNonNull(snapshot)));
    }
    public List<atf.eventuate.sql.SqlEffectsSnapshot> sql() { return sql.stream().map(SqlEntry::snapshot).toList(); }
    public List<atf.eventuate.sql.SqlEffectsSnapshot> sql(String phase) {
        return sql.stream().filter(entry -> entry.phase().equals(phase)).map(SqlEntry::snapshot).toList();
    }
    public List<OrderConvergenceSnapshot> convergences(String phase) {
        return convergences.stream().filter(entry -> entry.phase().equals(phase)).map(ConvergenceEntry::snapshot).toList();
    }
    public List<EventuateExchange> entries() { return captured.stream().map(Entry::exchange).toList(); }
    public List<EventuateExchange> entries(String phase) {
        return captured.stream().filter(entry -> entry.phase().equals(phase)).map(Entry::exchange).toList();
    }
    /** Scoped JUnit phase ownership; closing restores the caller even after an exception. */
    public PhaseScope inPhase(String phase) {
        if (!List.of("SETUP", "TEST BODY", "TEARDOWN").contains(phase)) throw new IllegalArgumentException("Unknown evidence phase");
        return new PhaseScope(phase);
    }
    public final class PhaseScope implements AutoCloseable {
        private final String previous;
        private boolean closed;
        private PhaseScope(String selected) { previous = phase; phase = selected; }
        @Override public void close() { if (!closed) { phase = previous; closed = true; } }
    }
    /** Completed responses only; failures are available through the ordered entries view. */
    public List<ApiExecutionResult> exchanges() {
        return entries().stream().filter(EventuateExchange.Completed.class::isInstance)
                .map(EventuateExchange.Completed.class::cast).map(EventuateExchange.Completed::result).toList();
    }
    public String source() {
        return captured.isEmpty() ? "NO_HTTP_EXECUTION" : entries().stream().map(entry -> entry.provenance().name())
                .distinct().collect(java.util.stream.Collectors.joining(" / "));
    }
}
