package atf.eventuate.live.cleanup;

import atf.eventuate.live.LiveDeadline;
import atf.sql.execution.SqlConnections;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;

/** Deletes only identities proved to belong to this invocation; no topic or foreign-data cleanup. */
public final class JdbcOwnedCleanup {
    private final SqlConnections connections;
    public JdbcOwnedCleanup(SqlConnections connections) { this.connections = java.util.Objects.requireNonNull(connections); }
    public CleanupSnapshot clean(OwnedData owned, Duration budget) throws SQLException {
        if (!owned.customerAttempted() && !owned.orderAttempted()) return CleanupSnapshot.notRequired();
        if (owned.orderAttempted() && !owned.terminalObserved())
            return new CleanupSnapshot(CleanupSnapshot.Status.UNCERTAIN, 0, 0, -1, -1,
                    "Saga terminal effects are unconfirmed; no deletion races an in-flight mutation");
        var deadline = new LiveDeadline(budget);
        int customers = 0, orders = 0;
        try (var connection = connections.open(deadline.remaining())) {
            connection.setAutoCommit(false);
            try {
                long customer = owned.customerId();
                if (owned.customerAttempted()) {
                    long found = identity(connection, deadline, "SELECT id FROM customer WHERE name = ?", owned.marker());
                    if (found != 0 && customer != 0 && found != customer) throw new SQLException("Owned customer identity changed; no deletion");
                    if (found == 0 && customer != 0 && identity(connection, deadline, "SELECT COUNT(*) FROM customer WHERE id = ?", customer) != 0)
                        throw new SQLException("Customer marker no longer proves ownership; no deletion");
                    customer = found;
                    if (customer == 0 && owned.customerId() == 0)
                        return new CleanupSnapshot(CleanupSnapshot.Status.UNCERTAIN, 0, 0, -1, -1,
                                "Customer dispatch is unacknowledged and not yet observed; no false cleanup success");
                    if (customer != 0) owned.customer(customer);
                }
                long order = owned.orderId();
                if (order == 0 && owned.orderAttempted()) {
                    if (!owned.customerAttempted() || customer == 0)
                        return new CleanupSnapshot(CleanupSnapshot.Status.UNCERTAIN, 0, 0, -1, -1, "Unacknowledged order identity; no broad deletion");
                    order = identity(connection, deadline, "SELECT id FROM orders WHERE customer_id = ?", customer);
                    if (order != 0) owned.order(order);
                }
                if (order != 0) {
                    long observed = identity(connection, deadline, "SELECT customer_id FROM orders WHERE id = ?", order);
                    if (observed != 0 && observed != owned.customerId()) throw new SQLException("Order does not belong to this invocation");
                    update(connection, deadline, "DELETE FROM customer_credit_reservations WHERE customer_id = ? AND credit_reservations_key = ?", customer, order);
                    orders = update(connection, deadline, "DELETE FROM orders WHERE id = ? AND customer_id = ?", order, customer);
                }
                if (owned.customerAttempted() && customer != 0) {
                    if (identity(connection, deadline, "SELECT COUNT(*) FROM orders WHERE customer_id = ?", customer) != 0
                            || identity(connection, deadline, "SELECT COUNT(*) FROM customer_credit_reservations WHERE customer_id = ?", customer) != 0)
                        throw new SQLException("Unowned related data prevents customer deletion; rollback required");
                    customers = update(connection, deadline, "DELETE FROM customer WHERE id = ? AND name = ?", customer, owned.marker());
                }
                connection.commit();
            } catch (SQLException | RuntimeException | Error failure) {
                try { connection.rollback(); } catch (SQLException secondary) { failure.addSuppressed(secondary); }
                throw failure;
            }
        }
        // A separate connection proves committed cleanup, rather than the writer's uncommitted view.
        try (var verify = connections.open(deadline.remaining())) {
            int remainingCustomers = (int) identity(verify, deadline, "SELECT COUNT(*) FROM customer WHERE name = ?", owned.marker());
            int remainingOrders = owned.orderId() == 0 ? 0
                    : (int) identity(verify, deadline, "SELECT COUNT(*) FROM orders WHERE id = ?", owned.orderId());
            int remainingReservations = owned.orderId() == 0 ? 0 : (int) identity(verify, deadline,
                    "SELECT COUNT(*) FROM customer_credit_reservations WHERE customer_id = ? AND credit_reservations_key = ?", owned.customerId(), owned.orderId());
            if (remainingCustomers != 0 || remainingOrders != 0 || remainingReservations != 0)
                throw new SQLException("Owned data remains after cleanup commit");
            return new CleanupSnapshot(CleanupSnapshot.Status.CLEAN, orders, customers, remainingOrders, remainingCustomers,
                    remainingReservations, "Independent committed readback");
        }
    }
    private static long identity(Connection connection, LiveDeadline deadline, String query, Object... values) throws SQLException {
        try (var statement = statement(connection, deadline, query, values); var rows = statement.executeQuery()) {
            if (!rows.next()) return 0;
            long value = rows.getLong(1);
            if (rows.wasNull() || rows.next()) throw new SQLException("Ambiguous owned-data lookup; no broad deletion");
            return value;
        }
    }
    private static int update(Connection connection, LiveDeadline deadline, String query, Object... values) throws SQLException {
        try (var statement = statement(connection, deadline, query, values)) {
            int affected = statement.executeUpdate();
            if (affected > 1) throw new SQLException("Unexpected cleanup population; rollback required");
            return affected;
        }
    }
    private static java.sql.PreparedStatement statement(Connection connection, LiveDeadline deadline, String query, Object[] values) throws SQLException {
        Duration remaining = deadline.remaining();
        connection.setNetworkTimeout(Runnable::run, Math.toIntExact(Math.max(1, remaining.toMillis())));
        var statement = connection.prepareStatement(query);
        try {
            statement.setQueryTimeout(Math.toIntExact(Math.max(1, (remaining.toMillis() + 999) / 1000)));
            for (int index = 0; index < values.length; index++) statement.setObject(index + 1, values[index]);
            return statement;
        } catch (SQLException | RuntimeException | Error failure) {
            try { statement.close(); } catch (SQLException secondary) { failure.addSuppressed(secondary); }
            throw failure;
        }
    }
}
