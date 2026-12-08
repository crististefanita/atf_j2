package atf.eventuate.live.cleanup;

/** Cleanup is a separate bounded operation, rather than a renewed business execution budget. */
public record CleanupSnapshot(Status status, int deletedOrders, int deletedCustomers, int remainingOrders,
                              int remainingCustomers, int remainingReservations, String diagnostic, OwnedData.Snapshot ownership) {
    public enum Status { NOT_REQUIRED, CLEAN, UNCERTAIN, FAILED }
    public CleanupSnapshot {
        java.util.Objects.requireNonNull(status); java.util.Objects.requireNonNull(diagnostic);
        if (deletedOrders < 0 || deletedOrders > 1 || deletedCustomers < 0 || deletedCustomers > 1)
            throw new IllegalArgumentException("Cleanup counts must describe bounded owned rows");
    }
    public CleanupSnapshot(Status status, int deletedOrders, int deletedCustomers, int remainingOrders,
                           int remainingCustomers, int remainingReservations, String diagnostic) {
        this(status, deletedOrders, deletedCustomers, remainingOrders, remainingCustomers, remainingReservations, diagnostic, null);
    }
    public CleanupSnapshot(Status status, int deletedOrders, int deletedCustomers, int remainingOrders, int remainingCustomers, String diagnostic) {
        this(status, deletedOrders, deletedCustomers, remainingOrders, remainingCustomers,
                status == Status.FAILED || status == Status.UNCERTAIN ? -1 : 0, diagnostic);
    }
    public boolean clean() {
        return (status == Status.CLEAN || status == Status.NOT_REQUIRED) && remainingOrders == 0 && remainingCustomers == 0 && remainingReservations == 0;
    }
    public CleanupSnapshot withOwnership(OwnedData owned) {
        return new CleanupSnapshot(status, deletedOrders, deletedCustomers, remainingOrders, remainingCustomers,
                remainingReservations, diagnostic, owned.snapshot());
    }
    public static CleanupSnapshot notRequired() { return new CleanupSnapshot(Status.NOT_REQUIRED, 0, 0, 0, 0, "No business mutation"); }
}
