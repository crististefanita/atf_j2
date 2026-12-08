package atf.eventuate.live;

import atf.eventuate.api.OrderObservation;
import atf.eventuate.evidence.EventuateEvidence;
import atf.eventuate.live.cleanup.*;
import atf.eventuate.live.kafka.*;
import atf.eventuate.live.readiness.LiveReadiness;
import atf.eventuate.live.sql.*;
import java.net.URI;
import java.time.Duration;
import java.util.List;

/** Real clients only. Readiness does not start infrastructure, create a topic or create business data. */
public final class LiveLabSession implements LiveLab {
    private final LiveSettings settings;
    private final LiveHttpClient http;
    private final KafkaObserver observer;
    private final LiveSqlWitness witness;
    private final JdbcOwnedCleanup cleanup;
    public LiveLabSession(LiveSettings settings, EventuateEvidence evidence) {
        this.settings = settings;
        http = new LiveHttpClient(settings, evidence::record);
        try { observer = new KafkaObserver(settings.bootstrap()); }
        catch (RuntimeException | Error failure) { http.close(); throw failure; }
        witness = LiveSqlWitness.mysql(settings, evidence::recordLiveSql);
        cleanup = new JdbcOwnedCleanup(remaining -> MysqlAccess.open(settings, cleanupUser(), cleanupPassword(), remaining));
    }
    @Override public String source() { return "REAL_EVENTUATE_APPLICATION"; }
    @Override public void check(LiveReadiness.Check check, LiveDeadline deadline) throws Exception {
        switch (check) {
            case KAFKA -> observer.prepare(List.of(LiveSettings.ORDER_TOPIC, LiveSettings.CUSTOMER_TOPIC), deadline);
            case ORDERS_HTTP -> http.health(settings.orders().resolve("/actuator/health"), deadline.remaining());
            case CUSTOMERS_HTTP -> http.health(settings.customers().resolve("/actuator/health"), deadline.remaining());
            case CDC_HTTP -> http.cdcReady(URI.create(System.getProperty("atf.eventuate.live.cdc", "http://atf-j2-eventuate-cdc:8080/actuator/health")),
                    deadline.cap(settings.readTimeout()));
            case SQL_SCHEMA -> witness.qualifySchema(deadline.cap(settings.readTimeout()));
            case SQL_READER -> {
                try (var connection = MysqlAccess.open(settings, settings.jdbcUser(), settings.jdbcPassword(), deadline.cap(settings.readTimeout()))) {
                    MysqlAccess.verify(connection, deadline.cap(settings.readTimeout()), false);
                }
            }
            case UNKNOWN_CUSTOMER_ABSENT -> witness.verifyUnknownReference(deadline.cap(settings.readTimeout()));
            case CLEANUP_AUTHORITY -> {
                try (var connection = MysqlAccess.open(settings, cleanupUser(), cleanupPassword(), deadline.cap(settings.readTimeout()))) {
                    MysqlAccess.verify(connection, deadline.cap(settings.readTimeout()), true);
                }
            }
        }
    }
    private static String cleanupUser() { return System.getProperty("atf.eventuate.cleanup.user", "atf_cleanup"); }
    private static String cleanupPassword() {
        String value = System.getProperty("atf.eventuate.cleanup.password", System.getenv("ATF_EVENTUATE_CLEANUP_PASSWORD"));
        if (value == null || value.isBlank()) throw new IllegalStateException("Explicit cleanup credential required before mutation");
        return value;
    }
    @Override public long createCustomer(String name, String credit, Duration remaining) { return http.createCustomer(name, credit, remaining); }
    @Override public long createOrder(long customer, String amount, Duration remaining) { return http.createOrder(customer, amount, remaining); }
    @Override public OrderObservation observe(long order, Duration remaining) { return http.observe(order, remaining); }
    @Override public KafkaEvidence terminal(Correlation expected, LiveDeadline deadline) {
        observer.await(events -> KafkaCorrelation.complete(events, expected), deadline);
        return observer.snapshot();
    }
    @Override public KafkaEvidence kafka() { return observer.snapshot(); }
    @Override public LiveSqlSnapshot sql(long order, long customer, Duration budget) throws Exception { return witness.read(order, customer, budget); }
    @Override public CleanupSnapshot cleanup(OwnedData data, Duration budget) throws Exception { return cleanup.clean(data, budget); }
    @Override public void close() throws Exception {
        LiveCompletion.finish(null, witness::close, observer::close, http::close);
    }
}
