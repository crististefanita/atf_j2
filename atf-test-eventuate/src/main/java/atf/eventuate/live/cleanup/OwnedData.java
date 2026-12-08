package atf.eventuate.live.cleanup;

import java.util.UUID;

/** Invocation-owned identity ledger. An attempted POST is never permission to replay it. */
public final class OwnedData {
    public record Snapshot(String marker, long customerId, long orderId, boolean customerAttempted,
                           boolean orderAttempted, boolean terminalObserved) { }
    private final String marker;
    private long customerId, orderId;
    private boolean customerAttempted, orderAttempted, terminalObserved;
    public OwnedData() { marker = "ATF-LIVE-" + UUID.randomUUID(); }
    private OwnedData(Snapshot value) {
        if (value == null || !value.marker().matches("ATF-LIVE-[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}")
                || value.customerId() < 0 || value.orderId() < 0) throw new IllegalArgumentException("Exact owned ledger required");
        marker = value.marker(); customerId = value.customerId(); orderId = value.orderId();
        customerAttempted = value.customerAttempted(); orderAttempted = value.orderAttempted(); terminalObserved = value.terminalObserved();
    }
    public Snapshot snapshot() { return new Snapshot(marker, customerId, orderId, customerAttempted, orderAttempted, terminalObserved); }
    public static OwnedData restore(Snapshot value) { return new OwnedData(value); }
    public String marker() { return marker; }
    public long customerId() { return customerId; }
    public long orderId() { return orderId; }
    public boolean customerAttempted() { return customerAttempted; }
    public boolean orderAttempted() { return orderAttempted; }
    public boolean terminalObserved() { return terminalObserved; }
    public void markTerminal() { terminalObserved = true; }
    public void dispatchCustomer() { customerAttempted = true; }
    public void dispatchOrder() { orderAttempted = true; }
    public void customer(long id) { if (id <= 0) throw new IllegalArgumentException("Positive customer identity required"); customerId = id; }
    public void order(long id) { if (id <= 0) throw new IllegalArgumentException("Positive order identity required"); orderId = id; }
}
