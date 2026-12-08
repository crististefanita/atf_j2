package atf.eventuate.tests.unit.live.cleanup;

import atf.eventuate.live.sql.MysqlAccess;
import atf.testkit.AtfUnitTest;
import java.lang.reflect.Proxy;
import java.sql.*;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Effective grants are qualified independently of configured account names, before any business write. */
@AtfUnitTest
class MysqlAccessContractTest {
    private static final String READER = "GRANT SELECT ON `eventuate`.* TO `reader`@`%`";
    private static final List<String> CLEANUP = List.of("customer", "orders", "customer_credit_reservations").stream()
            .map(table -> "GRANT SELECT, DELETE ON `eventuate`.`" + table + "` TO `cleanup`@`%`").toList();
    @Test void exactReaderAndScopedCleanupAreAdmitted() {
        assertDoesNotThrow(() -> MysqlAccess.verify(connection(List.of(READER)), Duration.ofSeconds(1), false));
        assertDoesNotThrow(() -> MysqlAccess.verify(connection(CLEANUP), Duration.ofSeconds(1), true));
    }
    @Test void BroadWriteRoleAndGrantOptionAreRefused() {
        for (String invalid : List.of("GRANT ALL PRIVILEGES ON `eventuate`.* TO `reader`@`%`",
                "GRANT DELETE ON `eventuate`.* TO `reader`@`%`", READER + " WITH GRANT OPTION", "GRANT `role` TO `reader`@`%`"))
            assertThrows(SQLException.class, () -> MysqlAccess.verify(connection(List.of(invalid)), Duration.ofSeconds(1), false));
        var broad = new java.util.ArrayList<>(CLEANUP); broad.add(READER);
        assertThrows(SQLException.class, () -> MysqlAccess.verify(connection(broad), Duration.ofSeconds(1), true));
    }
    @Test void MissingAuthorityIsRefused() {
        assertThrows(SQLException.class, () -> MysqlAccess.verify(connection(List.of()), Duration.ofSeconds(1), false));
        assertThrows(SQLException.class, () -> MysqlAccess.verify(connection(CLEANUP.subList(0, 2)), Duration.ofSeconds(1), true));
    }
    private static Connection connection(List<String> grants) {
        var row = new AtomicInteger(-1);
        var rows = proxy(ResultSet.class, (method, args) -> switch (method) {
            case "next" -> row.incrementAndGet() < grants.size();
            case "getString" -> grants.get(row.get());
            default -> null;
        });
        var statement = proxy(Statement.class, (method, args) -> {
            if (method.equals("executeQuery")) { assertEquals("SHOW GRANTS FOR CURRENT_USER", args[0]); return rows; }
            return null;
        });
        return proxy(Connection.class, (method, args) -> method.equals("createStatement") ? statement : null);
    }
    @FunctionalInterface private interface Call { Object apply(String method, Object[] args); }
    private static <T> T proxy(Class<T> type, Call call) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (self, method, args) -> call.apply(method.getName(), args)));
    }
}
