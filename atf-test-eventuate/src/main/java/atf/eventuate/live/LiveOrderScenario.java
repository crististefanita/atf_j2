package atf.eventuate.live;

import atf.eventuate.api.OrderObservation;
import atf.eventuate.await.OrderAwaiter;
import atf.eventuate.evidence.EventuateEvidence;
import atf.eventuate.live.cleanup.*;
import atf.eventuate.live.kafka.KafkaEvidence;
import atf.eventuate.live.readiness.LiveReadiness;
import atf.eventuate.live.sql.LiveSqlSnapshot;
import atf.eventuate.validation.OrderContract;
import java.time.Duration;
import java.util.List;

/** One prepared invocation, one dispatch per operation, independent witnesses and unconditional owned cleanup. */
public final class LiveOrderScenario {
    public enum Case { APPROVED, INSUFFICIENT_CREDIT, UNKNOWN_CUSTOMER }
    public record Result(long orderId, long customerId, OrderObservation terminal, LiveSqlSnapshot sql,
                         KafkaEvidence kafka, int customerPosts, int orderPosts) { }
    @FunctionalInterface public interface Factory { LiveLab open(LiveSettings settings, EventuateEvidence evidence) throws Exception; }
    private final LiveSettings settings;
    private final Factory factory;
    public LiveOrderScenario(LiveSettings settings) { this(settings, LiveLabSession::new); }
    /** Explicit controlled seam; the production constructor never substitutes a mock. */
    public LiveOrderScenario(LiveSettings settings, Factory factory) {
        this.settings = java.util.Objects.requireNonNull(settings); this.factory = java.util.Objects.requireNonNull(factory);
    }
    public Result execute(Case selected, EventuateEvidence evidence) throws Exception {
        var deadline = new LiveDeadline(settings.runBudget());
        LiveLab lab;
        try { lab = factory.open(settings, evidence); }
        catch (Exception | Error failure) {
            try { evidence.recordReadiness(new LiveReadiness.Snapshot("RESOURCE_INITIALIZATION", List.of(
                    new LiveReadiness.Entry(LiveReadiness.Check.KAFKA, false, failure.getClass().getName())))); }
            catch (RuntimeException | Error secondary) { if (secondary != failure) failure.addSuppressed(secondary); }
            throw failure;
        }
        var owned = new OwnedData();
        Throwable primary = null;
        try {
            LiveReadiness.verify(lab.source(), lab::check, deadline, evidence::recordReadiness);
            long customer = Long.MAX_VALUE;
            if (selected != Case.UNKNOWN_CUSTOMER) {
                Duration remaining = deadline.remaining(); owned.dispatchCustomer();
                customer = lab.createCustomer(owned.marker(), selected == Case.INSUFFICIENT_CREDIT ? "1.00" : "100.00", remaining);
            }
            owned.customer(customer);
            Duration remaining = deadline.remaining(); owned.dispatchOrder();
            long order = lab.createOrder(customer, "12.34", remaining); owned.order(order);
            String state = selected == Case.APPROVED ? "APPROVED" : "REJECTED";
            String reason = selected == Case.APPROVED ? null : selected.name();
            var expected = new OrderContract(order, state, reason);
            var awaiter = new OrderAwaiter(System::nanoTime, LiveOrderScenario::pause, evidence::recordConvergence);
            var observed = awaiter.awaitBounded(time -> lab.observe(order, time), expected,
                    deadline.remaining(), Duration.ofMillis(100));
            if (!observed.converged()) throw new AssertionError("LIVE order did not converge before the original deadline");
            String customerEvent = switch (selected) {
                case APPROVED -> "CustomerCreditReservedEvent";
                case INSUFFICIENT_CREDIT -> "CustomerCreditReservationFailedEvent";
                case UNKNOWN_CUSTOMER -> "CustomerValidationFailedEvent";
            };
            var kafka = lab.terminal(new LiveLab.Correlation(order, customer,
                    selected == Case.APPROVED ? "OrderApprovedEvent" : "OrderRejectedEvent", customerEvent), deadline);
            owned.markTerminal();
            var sql = lab.sql(order, customer, deadline.cap(settings.readTimeout()));
            return new Result(order, customer, observed.last(), sql, kafka, owned.customerAttempted() ? 1 : 0, 1);
        } catch (Exception | Error failure) { primary = failure; throw failure; }
        finally {
            LiveCompletion.finish(primary, () -> {
                final CleanupSnapshot cleanup;
                try {
                    cleanup = lab.cleanup(owned, settings.readTimeout()).withOwnership(owned);
                } catch (Exception | Error failure) {
                    try { evidence.recordCleanup(new CleanupSnapshot(CleanupSnapshot.Status.FAILED, 0, 0, -1, -1, failure.getClass().getName()).withOwnership(owned)); }
                    catch (RuntimeException | Error secondary) { if (failure != secondary) failure.addSuppressed(secondary); }
                    throw failure;
                }
                evidence.recordCleanup(cleanup);
                if (!cleanup.clean()) throw new IllegalStateException("Owned cleanup is " + cleanup.status());
            }, () -> evidence.recordKafka(lab.kafka()), lab::close);
        }
    }
    private static void pause(Duration duration) {
        try { Thread.sleep(duration); }
        catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); throw new IllegalStateException("LIVE convergence interrupted", interrupted); }
    }
}
