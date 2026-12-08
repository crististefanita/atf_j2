package atf.eventuate.live.readiness;

import atf.eventuate.live.LiveDeadline;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Reads only: every required boundary must pass before any business mutation is admitted. */
public final class LiveReadiness {
    public enum Check { KAFKA, ORDERS_HTTP, CUSTOMERS_HTTP, CDC_HTTP, SQL_SCHEMA, SQL_READER, UNKNOWN_CUSTOMER_ABSENT, CLEANUP_AUTHORITY }
    public record Entry(Check check, boolean ready, String diagnostic) { }
    public record Snapshot(String source, List<Entry> checks) {
        public Snapshot { checks = List.copyOf(checks); }
        public boolean ready() {
            return checks.size() == Check.values().length && checks.stream().allMatch(Entry::ready)
                    && checks.stream().map(Entry::check).collect(java.util.stream.Collectors.toSet())
                    .equals(java.util.EnumSet.allOf(Check.class));
        }
    }
    @FunctionalInterface public interface Probe { void verify(Check check, LiveDeadline deadline) throws Exception; }
    private LiveReadiness() { }
    public static void verify(String source, Probe probe, LiveDeadline deadline, Consumer<Snapshot> capture) throws Exception {
        var entries = new ArrayList<Entry>();
        Throwable primary = null;
        try {
            for (var check : Check.values()) {
                try { deadline.remaining(); probe.verify(check, deadline); entries.add(new Entry(check, true, "READY")); }
                catch (Exception | Error failure) {
                    entries.add(new Entry(check, false, failure.getClass().getName()));
                    throw failure;
                }
            }
        } catch (Exception | Error failure) { primary = failure; throw failure; }
        finally {
            try { capture.accept(new Snapshot(source, entries)); }
            catch (RuntimeException | Error failure) {
                if (primary == null) throw failure;
                if (primary != failure) primary.addSuppressed(failure);
            }
        }
    }
}
