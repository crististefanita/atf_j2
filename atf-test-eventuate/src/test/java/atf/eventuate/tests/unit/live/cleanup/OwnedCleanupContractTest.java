package atf.eventuate.tests.unit.live.cleanup;

import atf.eventuate.live.cleanup.*;
import atf.testkit.AtfUnitTest;
import java.sql.DriverManager;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Real embedded JDBC validates ownership and committed cleanup; it is not MySQL/CDC acceptance. */
@AtfUnitTest
class OwnedCleanupContractTest {
    @Test void unstartedBusinessWorkNeverOpensTheCleanupDatabase() throws Exception {
        var cleanup = new JdbcOwnedCleanup(remaining -> { throw new AssertionError("Unexpected database operation"); });
        assertTrue(cleanup.clean(new OwnedData(), Duration.ofSeconds(1)).clean());
    }
    @Test void removesOnlyOwnedRowsAndVerifiesTheCommittedState() throws Exception {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1";
        var owned = new OwnedData(); owned.dispatchCustomer(); owned.customer(1); owned.dispatchOrder(); owned.order(42);
        try (var connection = DriverManager.getConnection(url); var statement = connection.createStatement()) {
            statement.execute("CREATE TABLE customer(id BIGINT PRIMARY KEY, name VARCHAR(255))");
            statement.execute("CREATE TABLE orders(id BIGINT PRIMARY KEY, customer_id BIGINT)");
            statement.execute("CREATE TABLE customer_credit_reservations(customer_id BIGINT, credit_reservations_key BIGINT)");
            try (var insert = connection.prepareStatement("INSERT INTO customer VALUES (1, ?), (2, 'FOREIGN')")) {
                insert.setString(1, owned.marker()); insert.executeUpdate();
            }
            statement.execute("INSERT INTO orders VALUES (42,1),(43,2)");
            statement.execute("INSERT INTO customer_credit_reservations VALUES (1,42),(2,43)");
        }
        owned.markTerminal();
        var result = new JdbcOwnedCleanup(remaining -> DriverManager.getConnection(url)).clean(owned, Duration.ofSeconds(2));
        assertTrue(result.clean()); assertEquals(1, result.deletedCustomers()); assertEquals(1, result.deletedOrders());
        try (var connection = DriverManager.getConnection(url); var statement = connection.createStatement()) {
            for (String table : java.util.List.of("customer", "orders", "customer_credit_reservations"))
                try (var rows = statement.executeQuery("SELECT COUNT(*) FROM " + table)) { assertTrue(rows.next()); assertEquals(1, rows.getInt(1)); }
        }
    }
    @Test void anUnacknowledgedUnknownCustomerOrderIsUncertainAndNeverBroadlyDeleted() throws Exception {
        String url = "jdbc:h2:mem:" + UUID.randomUUID();
        var owned = new OwnedData(); owned.customer(Long.MAX_VALUE); owned.dispatchOrder();
        var result = new JdbcOwnedCleanup(remaining -> DriverManager.getConnection(url)).clean(owned, Duration.ofSeconds(1));
        assertEquals(CleanupSnapshot.Status.UNCERTAIN, result.status()); assertFalse(result.clean());
    }
    @Test void aReassignedCustomerIdentityCannotAuthorizeAnyDeletion() throws Exception {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        var owned = new OwnedData(); owned.dispatchCustomer(); owned.customer(1); owned.dispatchOrder(); owned.order(42);
        owned.markTerminal();
        try (var connection = DriverManager.getConnection(url); var statement = connection.createStatement()) {
            statement.execute("CREATE TABLE customer(id BIGINT PRIMARY KEY, name VARCHAR(255))");
            statement.execute("INSERT INTO customer VALUES (1, 'FOREIGN')");
        }
        assertThrows(java.sql.SQLException.class,
                () -> new JdbcOwnedCleanup(remaining -> DriverManager.getConnection(url)).clean(owned, Duration.ofSeconds(2)));
        try (var connection = DriverManager.getConnection(url); var statement = connection.createStatement();
             var rows = statement.executeQuery("SELECT name FROM customer WHERE id = 1")) {
            assertTrue(rows.next()); assertEquals("FOREIGN", rows.getString(1));
        }
    }
    @Test void pendingSagaCannotRaceCleanupEvenWithAcknowledgedIdentities() {
        var owned = new OwnedData(); owned.dispatchCustomer(); owned.customer(1); owned.dispatchOrder(); owned.order(42);
        assertDoesNotThrow(() -> {
            var result = new JdbcOwnedCleanup(remaining -> { throw new AssertionError("No destructive connection for pending saga"); })
                    .clean(owned, Duration.ofSeconds(2));
            assertEquals(CleanupSnapshot.Status.UNCERTAIN, result.status());
        });
    }
    @Test void ownedLedgerRetainsExactIdentityForExplicitLaterReconciliation() {
        var owned = new OwnedData(); owned.dispatchCustomer();
        var uncertain = new CleanupSnapshot(CleanupSnapshot.Status.UNCERTAIN, 0, 0, -1, -1, "Unacknowledged customer").withOwnership(owned);
        var restored = OwnedData.restore(uncertain.ownership());
        assertEquals(owned.marker(), restored.marker()); assertTrue(restored.customerAttempted());
        assertFalse(restored.orderAttempted()); assertEquals(0, restored.customerId());
        assertThrows(IllegalArgumentException.class, () -> OwnedData.restore(new OwnedData.Snapshot("FOREIGN", 1, 42, true, true, true)));
    }

    @Test void reconcilesOnlyTheExactFailedNativeInvocation(@org.junit.jupiter.api.io.TempDir java.nio.file.Path runDir) throws Exception {
        var json = atf.eventuate.publication.RunAudit.json();
        var type = "atf.eventuate.tests.e2e.EventuateApprovedOrderE2eTest";
        var method = "approvesOnlyAgainstIndependentEvidence(RecordedAssertions, EventuateEvidence)";
        var source = java.nio.file.Files.writeString(runDir.resolve("source-inputs.json"), "[]");
        var profile = java.nio.file.Files.writeString(runDir.resolve("profile.json"), "{}");
        var run = new atf.eventuate.publication.RunIdentity(UUID.randomUUID().toString(), "a".repeat(40),
                atf.eventuate.publication.RunAudit.digest(source), type, atf.eventuate.publication.RunAudit.digest(profile), "EXTENT");
        json.writeValue(runDir.resolve("run.json").toFile(), run);
        json.writeValue(runDir.resolve("execution.json").toFile(),
                java.util.Map.of("runId", run.runId(), "exitCode", 1, "sourceStable", true));
        var reports = java.nio.file.Files.createDirectory(runDir.resolve("reports"));
        var report = java.nio.file.Files.writeString(reports.resolve("report.html"), "<html></html>");
        var owned = new OwnedData();
        owned.dispatchCustomer();
        owned.customer(8);
        var readiness = new atf.eventuate.live.readiness.LiveReadiness.Snapshot("REAL_EVENTUATE_APPLICATION",
                java.util.Arrays.stream(atf.eventuate.live.readiness.LiveReadiness.Check.values())
                        .map(check -> new atf.eventuate.live.readiness.LiveReadiness.Entry(check, true, "READY")).toList());
        var invocation = java.util.Map.of("className", type, "method", method, "status", "FAIL", "profile", "LIVE_E2E",
                "httpSource", "LIVE_HTTP", "readiness", java.util.List.of(readiness), "cleanup", java.util.List.of(java.util.Map.of("ownership", owned.snapshot())),
                "http", java.util.List.of(java.util.Map.of("method", "POST", "path", "/customers", "requestBody",
                        json.writeValueAsString(java.util.Map.of("name", owned.marker())))), "customerPosts", 1, "orderPosts", 0);
        json.writeValue(reports.resolve("report.html.run.json").toFile(), java.util.Map.of("run", run, "html", "report.html",
                "htmlSha256", atf.eventuate.publication.RunAudit.digest(report), "invocations", java.util.List.of(invocation)));
        var nativeDir = java.nio.file.Files.createDirectory(runDir.resolve("native"));
        var xml = nativeDir.resolve("TEST-" + type + ".xml");
        var properties = new StringBuilder();
        atf.eventuate.publication.PublicationGate.properties(run).forEach((key, value) ->
                properties.append("<property name=\"").append(key).append("\" value=\"").append(value).append("\"/>"));
        String nativeResult = """
                <testsuite tests="1" failures="0" errors="1" skipped="0">
                  <properties>%s</properties>
                  <testcase classname="%s" name="%s"><error/></testcase>
                </testsuite>
                """.formatted(properties, type, method);
        java.nio.file.Files.writeString(xml, nativeResult);
        assertEquals(owned.snapshot(), OriginalCleanupEvidence.read(runDir).ownership());
        java.nio.file.Files.writeString(xml, nativeResult.replace(method, "differentMethod"));
        assertThrows(IllegalArgumentException.class, () -> OriginalCleanupEvidence.read(runDir));
    }
}
