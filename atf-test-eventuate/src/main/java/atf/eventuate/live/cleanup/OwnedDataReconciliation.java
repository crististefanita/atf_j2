package atf.eventuate.live.cleanup;

import atf.eventuate.live.*;
import atf.eventuate.live.sql.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;

/** Explicit bounded observation after a failed execution, never a business retry or replacement verdict. */
public final class OwnedDataReconciliation {
    private OwnedDataReconciliation() { }
    public static CleanupSnapshot reconcile(LiveSettings settings, OwnedData.Snapshot snapshot, String user, String password) throws Exception {
        return reconcile(settings, snapshot, user, password, ignored -> { });
    }
    public static CleanupSnapshot reconcile(LiveSettings settings, OwnedData.Snapshot snapshot, String user, String password,
            java.util.function.Consumer<LiveSqlSnapshot> capture) throws Exception {
        var owned = OwnedData.restore(snapshot);
        var deadline = new LiveDeadline(settings.readTimeout());
        try (var connection = MysqlAccess.open(settings, settings.jdbcUser(), settings.jdbcPassword(), deadline.remaining())) {
            MysqlAccess.verify(connection, deadline.remaining(), false);
            if (owned.customerAttempted()) {
                long customer = one(connection, deadline, "SELECT id FROM customer WHERE name = ?", owned.marker());
                if (customer != 0 && owned.customerId() != 0 && customer != owned.customerId()) throw new SQLException("Owned customer identity changed");
                if (customer != 0) owned.customer(customer);
                if (customer == 0 && owned.customerId() == 0) return uncertain(owned, "Customer commit remains unobserved");
            }
            if (owned.orderAttempted() && owned.orderId() == 0) {
                if (!owned.customerAttempted() || owned.customerId() == 0) return uncertain(owned, "Order lacks a uniquely owned customer correlation");
                long order = one(connection, deadline, "SELECT id FROM orders WHERE customer_id = ?", owned.customerId());
                if (order == 0) return uncertain(owned, "Order commit remains unobserved");
                owned.order(order);
            }
        }
        if (owned.orderAttempted()) try (var witness = LiveSqlWitness.mysql(settings, capture)) {
            var terminal = witness.read(owned.orderId(), owned.customerId(), deadline.remaining());
            if (!terminal.complete() || !terminal.readOnly()) return uncertain(owned, "Incomplete independent terminal witness");
            boolean previouslyRemoved = terminal.orders().isEmpty() && terminal.reservations().isEmpty() && owned.terminalObserved();
            if (!previouslyRemoved) {
                if (terminal.orders().size() != 1) return uncertain(owned, "Terminal order is unconfirmed");
                var order = terminal.orders().getFirst();
                if (order.id() != owned.orderId() || order.customerId() != owned.customerId()) throw new SQLException("Persisted ownership differs");
                boolean approved = order.state().equals("APPROVED"), rejected = order.state().equals("REJECTED");
                if ((!approved && !rejected) || terminal.reservations().size() != (approved ? 1 : 0))
                    return uncertain(owned, "Saga effects remain unsettled");
                owned.markTerminal();
            }
        }
        try (var connection = MysqlAccess.open(settings, user, password, deadline.remaining())) {
            MysqlAccess.verify(connection, deadline.remaining(), true);
        }
        var result = new JdbcOwnedCleanup(remaining -> MysqlAccess.open(settings, user, password, remaining))
                .clean(owned, deadline.remaining());
        return result.withOwnership(owned);
    }
    private static CleanupSnapshot uncertain(OwnedData owned, String reason) {
        return new CleanupSnapshot(CleanupSnapshot.Status.UNCERTAIN, 0, 0, -1, -1, reason).withOwnership(owned);
    }
    private static long one(Connection connection, LiveDeadline deadline, String sql, Object parameter) throws SQLException {
        connection.setNetworkTimeout(Runnable::run, Math.toIntExact(Math.max(1, deadline.remaining().toMillis())));
        try (var statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(Math.toIntExact(Math.max(1, (deadline.remaining().toMillis() + 999) / 1000)));
            statement.setObject(1, parameter);
            try (var rows = statement.executeQuery()) {
                if (!rows.next()) return 0;
                long value = rows.getLong(1); if (rows.wasNull() || value <= 0 || rows.next()) throw new SQLException("Ambiguous owned identity");
                return value;
            }
        }
    }
}
