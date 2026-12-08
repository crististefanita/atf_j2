package atf.eventuate.live;

/** Execute every finalizer, preserving the execution failure and the order of secondary failures. */
public final class LiveCompletion {
    @FunctionalInterface public interface Action { void run() throws Exception; }
    private LiveCompletion() { }
    public static void finish(Throwable primary, Action... actions) throws Exception {
        Throwable retained = primary;
        for (var action : actions) try { action.run(); }
        catch (Exception | Error secondary) {
            if (retained == null) retained = secondary;
            else if (retained != secondary) retained.addSuppressed(secondary);
        }
        if (primary == null) {
            if (retained instanceof Exception failure) throw failure;
            if (retained instanceof Error failure) throw failure;
        }
    }
}
