package atf.eventuate.tests.unit.publication;

import atf.eventuate.evidence.EventuateEvidence;
import atf.eventuate.publication.*;
import atf.eventuate.reporting.*;
import atf.eventuate.review.CapturedEvidenceReview.Case;
import atf.reporting.artifact.ReportArtifactProfile;
import atf.reporting.artifact.ReportArtifactProfile.*;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.testkit.AtfUnitTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Real renderer plus controlled native XML qualify the gate, not application E2E execution. */
@AtfUnitTest
class PublicationGateContractTest {
    @Test void projectsCapturedTransportLabelsWithoutRelabelingUnknownAsMock(@TempDir Path root) throws Exception {
        for (String renderer : List.of("EXTENT", "FALLBACK")) {
            for (var provenance : atf.core.http.transport.ApiTransportProvenance.values()) {
                var evidence = new EventuateEvidence();
                var request = atf.core.http.request.ApiRequest.of("GET", "/orders/42");
                var response = new atf.core.http.response.ApiResponse(200, "{\"orderId\":42}", Map.of(),
                        java.time.Duration.ZERO, "http://protocol.invalid/orders/42");
                evidence.record(new atf.eventuate.evidence.EventuateExchange.Completed(new atf.core.http.response.ApiExecutionResult(
                        response, 1, java.time.Duration.ZERO, List.of(), List.of(), request, provenance)));
                Path html;
                try (var report = new ComponentReportRun(root.resolve(renderer + provenance), ComponentReportRun.Renderer.valueOf(renderer))) {
                    html = report.reportPath();
                    report.publish("ProtocolFixture", "atf.eventuate.tests.unit.publication", "probe",
                            "Controlled provenance fixture · application NOT RUN", List.of(Fixture.phase("TEST BODY", "Protocol fixture assertion")),
                            AtfReportStatus.PASS, evidence);
                }
                String expected = switch (provenance) {
                    case LIVE_HTTP -> "Observed LIVE exchange";
                    case ACCEPTANCE_MOCK -> "Observed mock exchange";
                    case UNKNOWN -> "Observed exchange · unknown provenance";
                };
                assertTrue(Files.readString(html).contains(expected));
                var captured = RunAudit.json().readValue(RunAudit.sidecar(html).toFile(), RunAudit.Receipt.class);
                assertEquals(provenance.name(), captured.invocations().getFirst().httpSource());
            }
        }
    }
    @Test void acceptsAConsistentControlForBothRenderers(@TempDir Path root) throws Exception {
        for (String renderer : List.of("EXTENT", "FALLBACK")) {
            var fixture = new Fixture(root.resolve(renderer), renderer);
            var verdict = fixture.verify(0, Map.of());
            assertTrue(verdict.accepted(), verdict.findings().toString());
            assertEquals("PASS", verdict.nativeVerdict()); assertEquals("PASS", verdict.reportAudit());
            var destination = root.resolve("public-" + renderer);
            var published = PublicDossier.publish(fixture.receipt, List.of(fixture.xml), destination, verdict);
            PublicDossier.verify(destination, published);
            assertFalse(Files.readString(destination.resolve("receipt.json")).contains("surefire.test.class.path"));
            Files.writeString(destination.resolve("report.html"), "tampered");
            assertThrows(IllegalStateException.class, () -> PublicDossier.verify(destination, published));
        }
    }
    @Test void refusesMissingXmlSkippedCasesAndDivergentNativeTotals(@TempDir Path root) throws Exception {
        var fixture = new Fixture(root, "EXTENT");
        String original = Files.readString(fixture.xml);
        for (String mutant : List.of(original.replace("skipped=\"0\"", "skipped=\"1\"").replace("</testcase>", "<skipped/></testcase>"),
                original.replace("tests=\"1\"", "tests=\"2\""))) {
            Files.writeString(fixture.xml, mutant);
            var refused = fixture.verify(0, Map.of());
            assertFalse(refused.accepted()); assertNotEquals("PASS", refused.nativeVerdict());
        }
        Files.delete(fixture.xml);
        assertFalse(fixture.verify(0, Map.of()).accepted());
    }
    @Test void refusesAnotherRunEvenWhenItsHashIsUpdated(@TempDir Path root) throws Exception {
        var first = new Fixture(root.resolve("first"), "EXTENT");
        var second = new Fixture(root.resolve("second"), "EXTENT");
        Files.copy(second.html, first.html, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        first.rehash();
        assertTrue(first.verify(0, Map.of()).findings().contains("PUBLICATION-HTML-RUN-IDENTITY"));
    }
    @Test void refusesMissingAssertionAndMissingPublishedHtml(@TempDir Path root) throws Exception {
        var fixture = new Fixture(root, "EXTENT");
        Files.writeString(fixture.html, Files.readString(fixture.html).replace("Known assertion", "Removed assertion"));
        fixture.rehash();
        assertTrue(fixture.verify(0, Map.of()).findings().contains("PUBLICATION-INDEPENDENT-REPORT-PROFILE"));
        Files.delete(fixture.html);
        assertFalse(fixture.verify(0, Map.of()).accepted());
    }
    @Test void refusesSyntheticFactsPresentedAsApplicationE2e(@TempDir Path root) throws Exception {
        var fixture = new Fixture(root, "EXTENT");
        var verdict = fixture.verify(0, Map.of(Fixture.CASE, new PublicationGate.ApplicationExpectation("APPROVED", null, 1, 1)));
        assertFalse(verdict.accepted()); assertEquals("NOT_RUN", verdict.application());
        assertTrue(verdict.findings().contains("PUBLICATION-APPLICATION-EVIDENCE"));
    }
    @Test void refusesPrivateMetadataAndAnExecutionFailureOutsideTheCases(@TempDir Path root) throws Exception {
        var fixture = new Fixture(root, "EXTENT");
        var failedProcess = fixture.verify(1, Map.of());
        assertEquals("FAIL", failedProcess.nativeVerdict()); assertFalse(failedProcess.accepted());
        Files.writeString(fixture.html, Files.readString(fixture.html).replace("</body>", "<p>user.home=C:\\Users\\Private\\secret</p></body>"));
        fixture.rehash();
        assertTrue(fixture.verify(0, Map.of()).findings().contains("PUBLICATION-PRIVATE-METADATA"));
    }
    @Test void publicationRejectsInputsChangedAfterQualification(@TempDir Path root) throws Exception {
        var fixture = new Fixture(root.resolve("private"), "EXTENT");
        var accepted = fixture.verify(0, Map.of()); assertTrue(accepted.accepted(), accepted.findings().toString());
        Files.writeString(fixture.xml, Files.readString(fixture.xml) + "\n");
        assertThrows(IllegalStateException.class, () -> PublicDossier.publish(fixture.receipt, List.of(fixture.xml), root.resolve("public"), accepted));
        assertFalse(Files.exists(root.resolve("public")));
    }
    private static final class Fixture {
        private static final String TYPE = "atf.eventuate.tests.unit.publication.PublicationProbe";
        private static final Case CASE = new Case(TYPE, "probe");
        private final Path html, xml, receipt;
        private final RunIdentity run;
        private final ReportArtifactProfile profile;
        private Fixture(Path directory, String renderer) throws Exception {
            Files.createDirectories(directory);
            run = new RunIdentity(UUID.randomUUID().toString(), "a".repeat(40), "b".repeat(64), TYPE, "c".repeat(64), renderer);
            var previous = new java.util.HashMap<String, String>();
            PublicationGate.properties(run).forEach((key, value) -> { previous.put(key, System.getProperty(key)); System.setProperty(key, value); });
            Path output;
            try (var report = new ComponentReportRun(directory, ComponentReportRun.Renderer.valueOf(renderer))) {
                output = report.reportPath();
                var phases = List.of(phase("SETUP", "Setup fixture"), phase("TEST BODY", "Known assertion"), phase("TEARDOWN", "Teardown fixture"));
                report.publish("PublicationProbe", "atf.eventuate.tests.unit.publication", "probe", "Controlled metadata", phases,
                        AtfReportStatus.PASS, new EventuateEvidence());
            } finally { previous.forEach((key, value) -> { if (value == null) System.clearProperty(key); else System.setProperty(key, value); }); }
            html = output; receipt = RunAudit.sidecar(html); xml = directory.resolve("native.xml");
            var properties = new StringBuilder();
            PublicationGate.properties(run).forEach((key, value) -> properties.append("<property name=\"").append(key)
                    .append("\" value=\"").append(value).append("\"/>"));
            Files.writeString(xml, "<testsuite tests=\"1\" failures=\"0\" errors=\"0\" skipped=\"0\"><properties>" + properties
                    + "</properties><testcase classname=\"" + TYPE + "\" name=\"probe\"></testcase></testsuite>");
            profile = new ReportArtifactProfile(Renderer.valueOf(renderer), List.of(new Scenario("PublicationProbe", "Controlled metadata",
                    AtfReportStatus.PASS, List.of(expected("SETUP", "Setup fixture"), expected("TEST BODY", "Known assertion"),
                    expected("TEARDOWN", "Teardown fixture")))));
        }
        private static PhaseEvidence phase(String name, String assertion) {
            return new PhaseEvidence(name, List.of(new AtfAssertion(assertion, "expected", "expected", true)), AtfReportStatus.PASS, "", null);
        }
        private static Phase expected(String name, String assertion) {
            return new Phase(name, AtfReportStatus.PASS, List.of(new Assertions("Component assertions", List.of(new Comparison(assertion, true)))));
        }
        private PublicationGate.Result verify(int exit, Map<Case, PublicationGate.ApplicationExpectation> application) {
            return PublicationGate.verify(receipt, List.of(xml), run, Set.of(CASE), profile, exit, application);
        }
        private void rehash() throws Exception {
            var original = RunAudit.json().readValue(receipt.toFile(), RunAudit.Receipt.class);
            RunAudit.json().writeValue(receipt.toFile(), new RunAudit.Receipt(original.schemaVersion(), original.run(), original.html(),
                    RunAudit.digest(html), original.invocations()));
        }
    }
}
