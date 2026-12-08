package atf.eventuate.tests.support.publication;

import atf.eventuate.publication.RunAudit;
import atf.reporting.artifact.ReportArtifactProfile;
import atf.reporting.artifact.ReportArtifactProfile.*;
import atf.reporting.contract.AtfReportStatus;
import java.util.ArrayList;
import java.util.List;

/** Fixed business comparison inventory; dynamic request identities come from the separate captured receipt, never HTML. */
final class LiveExpectedProfiles {
    private LiveExpectedProfiles() { }
    static Scenario scenario(String type, String title, RunAudit.Invocation capture, boolean reserved) {
        var body = new ArrayList<Evidence>();
        body.add(observation("Application readiness · READY", List.of("Execution source")));
        for (var http : capture.http()) body.add(new HttpExchange(http.method() + " " + http.path() + " — Observed LIVE exchange",
                true, true, List.of("Request body", "Response body"), List.of(), AtfReportStatus.INFO));
        body.add(new Observation("Order convergence · CONVERGED", List.of("Convergence outcome", "Expected order ID", "Expected order state",
                "Expected rejection reason", "Convergence budget", "Poll interval", "Convergence elapsed", "Observation count"),
                List.of("Convergence observations")));
        body.add(observation("Kafka observer · LIVE", List.of("Observer group", "Ready before mutation", "Offset commit")));
        body.add(observation("SQL witness · LIVE · COMPLETE", List.of("SQL provenance", "Independent read-only connection", "Requested order ID", "SQL elapsed")));
        body.add(observation("Owned cleanup · CLEAN", List.of("Cleanup outcome")));
        var names = new ArrayList<>(List.of("HTTP source is real", "One order POST; no mutation replay", "Customer POST count",
                "Terminal HTTP identity", "Terminal HTTP state", "Terminal HTTP reason", "Observer ready before the first mutation",
                "Observer group is independently owned", "Kafka partition baselines captured", "Real OrderCreated event observed",
                "Real terminal order event observed", "Distinct broker message identities", "Broker offsets follow the captured baseline",
                "Independent SQL capture is complete", "Independent SQL connection is read-only", "Exactly one persisted order",
                "SQL order identity", "SQL customer identity", "SQL state independently agrees", "SQL amount is exact", "SQL rejection code",
                "Independent credit reservation count"));
        if (reserved) names.addAll(List.of("Reservation belongs to this customer", "Reservation belongs to this order", "Reserved amount is exact"));
        names.addAll(List.of("Two captured SELECT templates", "All application preconditions qualified", "Owned data cleanup committed",
                "One correlated OrderCreated event", "Kafka customer identity is exact", "Kafka customer matches independent SQL",
                "One correlated customer reply", "Customer reply order identity is exact", "Customer reply matches independent SQL order"));
        body.add(new Assertions("E2E assertions", names.stream().map(name -> new Comparison(name, true)).toList()));
        // The renderer omits empty phases. All LIVE evidence belongs to TEST BODY.
        return new Scenario(type, title, AtfReportStatus.PASS, List.of(new Phase("TEST BODY", AtfReportStatus.PASS, body)));
    }
    private static Observation observation(String title, List<String> fields) {
        return new Observation(title, fields, List.of("Captured LIVE facts"));
    }
}
