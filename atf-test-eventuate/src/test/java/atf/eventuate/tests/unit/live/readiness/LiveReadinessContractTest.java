package atf.eventuate.tests.unit.live.readiness;

import atf.eventuate.api.OrderObservation;
import atf.eventuate.evidence.EventuateEvidence;
import atf.eventuate.live.*;
import atf.eventuate.live.cleanup.*;
import atf.eventuate.live.kafka.KafkaEvidence;
import atf.eventuate.live.readiness.LiveReadiness;
import atf.eventuate.live.sql.LiveSqlSnapshot;
import atf.testkit.AtfUnitTest;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Controlled ports prove orchestration policy; they do not execute or certify the application. */
@AtfUnitTest
class LiveReadinessContractTest {
    private static LiveSettings settings() {
        return new LiveSettings(URI.create("http://orders.invalid"), URI.create("http://customers.invalid"), "unused:9092",
                "jdbc:mysql://database.invalid/eventuate", "reader", "unused", Duration.ofSeconds(15), Duration.ofSeconds(2));
    }
    @Test void everyUnreadyBoundaryRefusesBothBusinessMutationsAndStillCloses() {
        for (var check : LiveReadiness.Check.values()) {
            var evidence = new EventuateEvidence(); var lab = new Controlled(); lab.refuse = check;
            var failure = assertThrows(IllegalStateException.class,
                    () -> new LiveOrderScenario(settings(), (config, sink) -> lab).execute(LiveOrderScenario.Case.APPROVED, evidence));
            assertSame(lab.primary, failure); assertEquals(0, lab.customers); assertEquals(0, lab.orders);
            assertEquals(1, lab.closes); assertEquals(1, lab.cleanups);
            assertFalse(evidence.readiness().getFirst().ready());
            assertEquals(check, evidence.readiness().getFirst().checks().getLast().check());
            assertTrue(evidence.cleanup().getLast().clean());
        }
    }
    @Test void successfulDispatchIsSingleAndCleanupRunsBeforeReturningCapturedWitnesses() throws Exception {
        var evidence = new EventuateEvidence(); var lab = new Controlled();
        var result = new LiveOrderScenario(settings(), (config, sink) -> lab).execute(LiveOrderScenario.Case.APPROVED, evidence);
        assertEquals(42, result.orderId()); assertEquals(1, lab.customers); assertEquals(1, lab.orders);
        assertEquals(1, lab.cleanups); assertEquals(1, lab.closes);
        assertTrue(evidence.readiness().getFirst().ready());
        assertEquals("CONTROLLED_PORTS", evidence.readiness().getFirst().source());
        assertTrue(evidence.cleanup().getLast().clean());
    }
    @Test void failureAfterDispatchRetainsCauseAndOrdersAllCleanupAndCloseFailures() {
        var evidence = new EventuateEvidence(); var lab = new Controlled(); lab.failAfterDispatch = true; lab.failCleanup = true;
        var failure = assertThrows(IllegalStateException.class,
                () -> new LiveOrderScenario(settings(), (config, sink) -> lab).execute(LiveOrderScenario.Case.APPROVED, evidence));
        assertSame(lab.primary, failure); assertEquals(1, lab.customers); assertEquals(1, lab.orders);
        assertEquals(1, lab.cleanups); assertEquals(1, lab.closes);
        var secondary = List.of(failure.getSuppressed());
        assertTrue(secondary.getFirst() instanceof atf.eventuate.await.OrderConvergenceFailure);
        assertEquals(List.of(lab.cleanupFailure, lab.closeFailure), secondary.subList(1, secondary.size()));
        assertEquals(CleanupSnapshot.Status.FAILED, evidence.cleanup().getLast().status());
    }
    @Test void failedReadinessPublicationDoesNotReplaceTheRefusal() {
        var primary = new IllegalArgumentException("unready"); var secondary = new IllegalStateException("publication");
        var actual = assertThrows(IllegalArgumentException.class, () -> LiveReadiness.verify("CONTROLLED_PORTS",
                (check, deadline) -> { throw primary; }, new LiveDeadline(Duration.ofSeconds(1)), snapshot -> { throw secondary; }));
        assertSame(primary, actual); assertArrayEquals(new Throwable[]{secondary}, actual.getSuppressed());
    }
    @Test void uncertainCleanupIsCapturedOnceAndCannotReturnAFalseSuccess() {
        var evidence = new EventuateEvidence(); var lab = new Controlled(); lab.uncertainCleanup = true;
        var failure = assertThrows(IllegalStateException.class,
                () -> new LiveOrderScenario(settings(), (config, sink) -> lab).execute(LiveOrderScenario.Case.APPROVED, evidence));
        assertTrue(failure.getMessage().contains("UNCERTAIN"));
        assertEquals(1, evidence.cleanup().size()); assertEquals(CleanupSnapshot.Status.UNCERTAIN, evidence.cleanup().getFirst().status());
        assertNotNull(evidence.cleanup().getFirst().ownership()); assertEquals(1, lab.closes);
    }
    private static final class Controlled implements LiveLab {
        private final IllegalStateException primary = new IllegalStateException("original laboratory refusal");
        private final IllegalStateException cleanupFailure = new IllegalStateException("cleanup failed");
        private final IllegalStateException closeFailure = new IllegalStateException("close failed");
        private LiveReadiness.Check refuse;
        private boolean failAfterDispatch, failCleanup, uncertainCleanup;
        private int customers, orders, cleanups, closes;
        @Override public String source() { return "CONTROLLED_PORTS"; }
        @Override public void check(LiveReadiness.Check check, LiveDeadline deadline) { if (check == refuse) throw primary; }
        @Override public long createCustomer(String name, String credit, Duration remaining) { customers++; return 1; }
        @Override public long createOrder(long customer, String amount, Duration remaining) { orders++; return 42; }
        @Override public OrderObservation observe(long order, Duration remaining) {
            if (failAfterDispatch) throw primary;
            return new OrderObservation(order, "APPROVED", null);
        }
        @Override public KafkaEvidence terminal(Correlation expected, LiveDeadline deadline) { return kafka(); }
        @Override public KafkaEvidence kafka() { return new KafkaEvidence("controlled", refuse == null, List.of(), List.of()); }
        @Override public LiveSqlSnapshot sql(long order, long customer, Duration budget) {
            return new LiveSqlSnapshot(order, customer, List.of(), List.of(), List.of(), true, Duration.ZERO, "");
        }
        @Override public CleanupSnapshot cleanup(OwnedData data, Duration budget) {
            cleanups++;
            if (failCleanup) throw cleanupFailure;
            if (uncertainCleanup) return new CleanupSnapshot(CleanupSnapshot.Status.UNCERTAIN, 0, 0, -1, -1, "Controlled uncertainty");
            return data.orderAttempted() ? new CleanupSnapshot(CleanupSnapshot.Status.CLEAN, 1, customers, 0, 0, "Controlled cleanup")
                    : CleanupSnapshot.notRequired();
        }
        @Override public void close() { closes++; if (failCleanup) throw closeFailure; }
    }
}
