package atf.eventuate.live;

import atf.eventuate.api.OrderObservation;
import atf.eventuate.live.cleanup.CleanupSnapshot;
import atf.eventuate.live.cleanup.OwnedData;
import atf.eventuate.live.kafka.KafkaEvidence;
import atf.eventuate.live.readiness.LiveReadiness;
import atf.eventuate.live.sql.LiveSqlSnapshot;
import java.time.Duration;

/** Explicit composition seam for controlled contracts; the default factory always opens real clients. */
public interface LiveLab extends AutoCloseable {
    record Correlation(long order, long customer, String terminalEvent, String customerEvent) { }
    String source();
    void check(LiveReadiness.Check check, LiveDeadline deadline) throws Exception;
    long createCustomer(String name, String credit, Duration remaining);
    long createOrder(long customer, String amount, Duration remaining);
    OrderObservation observe(long order, Duration remaining);
    KafkaEvidence terminal(Correlation expected, LiveDeadline deadline);
    KafkaEvidence kafka();
    LiveSqlSnapshot sql(long order, long customer, Duration budget) throws Exception;
    CleanupSnapshot cleanup(OwnedData data, Duration budget) throws Exception;
    @Override void close() throws Exception;
}
