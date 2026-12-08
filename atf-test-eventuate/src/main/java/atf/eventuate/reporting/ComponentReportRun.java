package atf.eventuate.reporting;
import atf.eventuate.evidence.EventuateEvidence;
import atf.reporting.audit.AssertionAuditReport;
import atf.reporting.configuration.ReportingSettings;
import atf.reporting.contract.AtfReportPorts;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.html.HtmlReportSession;
import atf.reporting.model.diagnostic.ReportPhaseDiagnostic;
import atf.reporting.security.SensitiveDataRedactor;
import java.nio.file.Path;
import java.nio.file.Files;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Serial JUnit run owner; one session per selected class/suite and a fresh scenario per invocation. */
public final class ComponentReportRun implements AutoCloseable {
    public enum Renderer { EXTENT, FALLBACK }
    private final AtfReportPorts.Session session;
    private final ReportingSettings settings;
    private final SensitiveDataRedactor redactor = new SensitiveDataRedactor();
    private final Thread owner = Thread.currentThread();
    private boolean closed;
    private final atf.eventuate.publication.RunAudit audit;
    public ComponentReportRun(Path directory, Renderer renderer) {
        audit = new atf.eventuate.publication.RunAudit(renderer.name());
        try { Files.createDirectories(directory); } catch (java.io.IOException failure) { throw new java.io.UncheckedIOException(failure); }
        Path file = directory.resolve("eventuate-" + renderer.name().toLowerCase(java.util.Locale.ROOT) + "-"
                + Instant.now().toString().replace(':', '-') + "-" + UUID.randomUUID().toString().substring(0, 8) + ".html");
        settings = atf.reporting.configuration.AtfReportConfigurationLoader.load().reportingSettings();
        session = renderer == Renderer.EXTENT ? new ExtentReportSession(file, settings)
                : new HtmlReportSession(file, settings);
    }
    public String display(String name, String value) { return redactor.redactField(name, value); }
    public int previewLimit() { return settings.assertionMaxDisplayCharacters(); }
    public void publish(String testClass, String testPackage, String method, String title, List<PhaseEvidence> phases,
                        AtfReportStatus status, EventuateEvidence evidence) {
        requireOwner();
        audit.capture(testPackage + "." + testClass, method, title, status.name(), phases, evidence);
        var live = evidence.profile() == EventuateEvidence.Profile.LIVE_E2E;
        var tags = new java.util.ArrayList<>(live ? List.of("e2e", "eventuate", "live", "kafka", "sql")
                : evidence.sql().isEmpty() ? List.of("component", "eventuate", "mock") : List.of("component", "eventuate", "sql", "embedded"));
        if (audit.identity().qualified()) tags.add(audit.identity().marker());
        try (var scenario = session.startScenario(testClass, testPackage, title, tags)) {
            for (var data : phases) try (var phase = scenario.startPhase(data.name())) {
                phase.detail("HTTP evidence source", evidence.source());
                if (data.timing() != null) phase.executionTiming(data.timing());
                LiveEvidencePublisher.readiness(phase, evidence, data.name());
                ApiEvidencePublisher.publish(phase, evidence.entries(data.name()), data.status());
                ConvergenceEvidencePublisher.publish(phase, evidence.convergences(data.name()));
                SqlEvidencePublisher.publish(phase, evidence.sql(data.name()));
                LiveEvidencePublisher.publish(phase, evidence, data.name());
                AssertionAuditReport.publishStep(phase, live ? "E2E assertions" : "Component assertions", data.checks(), AtfReportStatus.INFO);
                if (!data.diagnostic().isBlank()) phase.diagnostic(ReportPhaseDiagnostic.Kind.EXECUTION_FAILURE, redactor.redactText(data.diagnostic()));
                phase.complete(data.status());
            }
            scenario.complete(status);
        }
    }
    private void requireOwner() {
        if (closed || Thread.currentThread() != owner) throw new IllegalStateException("Closed report or concurrent publication; component runs are serial");
    }
    public Path reportPath() { return session.reportPath().toAbsolutePath().normalize(); }
    @Override public void close() {
        if (closed) return;
        requireOwner(); session.close(); closed = true;
        if (!Files.isRegularFile(reportPath())) throw new IllegalStateException("Report was not published");
        audit.complete(reportPath());
    }
}
