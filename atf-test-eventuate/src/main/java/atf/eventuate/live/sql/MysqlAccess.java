package atf.eventuate.live.sql;

import atf.eventuate.live.LiveSettings;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Properties;
import java.util.Set;

/** Pinned laboratory principal policy; cleanup never borrows the read-only witness or application account. */
public final class MysqlAccess {
    private MysqlAccess() { }
    public static Connection open(LiveSettings settings, String user, String password, Duration remaining) throws SQLException {
        var properties = new Properties();
        properties.setProperty("user", user); properties.setProperty("password", password);
        String millis = Long.toString(Math.max(1, remaining.toMillis()));
        properties.setProperty("connectTimeout", millis); properties.setProperty("socketTimeout", millis);
        return DriverManager.getConnection(settings.jdbcUrl(), properties);
    }
    public static void verify(Connection connection, Duration remaining, boolean cleanup) throws SQLException {
        connection.setNetworkTimeout(Runnable::run, Math.toIntExact(Math.max(1, remaining.toMillis())));
        var required = new java.util.HashSet<>(Set.of("customer", "orders", "customer_credit_reservations"));
        boolean selected = false;
        try (var statement = connection.createStatement()) {
            statement.setQueryTimeout(Math.toIntExact(Math.max(1, (remaining.toMillis() + 999) / 1000)));
            try (var grants = statement.executeQuery("SHOW GRANTS FOR CURRENT_USER")) {
                while (grants.next()) {
                    String grant = grants.getString(1);
                    if (grant.startsWith("GRANT USAGE ON *.* TO ") && !grant.contains("WITH GRANT OPTION")) continue;
                    if (!cleanup && grant.startsWith("GRANT SELECT ON `eventuate`.* TO ") && !grant.contains("WITH GRANT OPTION")) {
                        selected = true; continue;
                    }
                    boolean accepted = false;
                    if (cleanup && !grant.contains("WITH GRANT OPTION")) for (var table : Set.copyOf(required))
                        if (grant.startsWith("GRANT SELECT, DELETE ON `eventuate`.`" + table + "` TO ")) {
                            required.remove(table); accepted = true; break;
                        }
                    if (!accepted) throw new SQLException("Unreviewed effective laboratory privileges; mutation refused");
                }
            }
        }
        if (cleanup ? !required.isEmpty() : !selected) throw new SQLException("Required laboratory privileges are missing");
    }
}
