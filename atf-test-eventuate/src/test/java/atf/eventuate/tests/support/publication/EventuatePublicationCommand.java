package atf.eventuate.tests.support.publication;

import atf.eventuate.publication.*;
import atf.eventuate.review.CapturedEvidenceReview.Case;
import atf.eventuate.tests.component.*;
import atf.eventuate.tests.e2e.*;
import atf.eventuate.tests.suites.*;
import atf.eventuate.tests.support.acceptance.profile.EventuateExpectedProfiles;
import atf.reporting.artifact.ReportArtifactProfile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** JUnit selection and business expectations stay in test support; the gate itself remains a reusable read-only consumer. */
public final class EventuatePublicationCommand {
    private static final List<Class<?>> MOCK = List.of(EventuateApiContractComponentTest.class,
            EventuateConvergenceComponentTest.class, EventuateMessageEvidenceComponentTest.class);
    private static final List<Class<?>> LIVE = List.of(EventuateApprovedOrderE2eTest.class,
            EventuateInsufficientCreditE2eTest.class, EventuateUnknownCustomerE2eTest.class);
    private EventuatePublicationCommand() { }
    public static void main(String[] args) throws Exception {
        if (args.length != 3) throw new IllegalArgumentException("Expected selection ID, original run directory and public output or '-'");
        Path root = Path.of(args[1]).toRealPath();
        int exit = 1;
        PublicationGate.Result qualified = null;
        try {
            var run = RunAudit.json().readValue(root.resolve("run.json").toFile(), RunIdentity.class);
            var execution = RunAudit.json().readTree(root.resolve("execution.json").toFile());
            if (!execution.path("runId").asText().equals(run.runId()) || !execution.path("exitCode").isIntegralNumber()
                    || !execution.path("exitCode").canConvertToInt()) throw new IllegalArgumentException("Original native execution receipt required");
            if (!execution.path("sourceStable").asBoolean(false) || !execution.path("logAvailable").asBoolean(false)
                    || !execution.path("log").asText().equals("maven.log")
                    || !RunAudit.digest(root.resolve("maven.log")).equals(execution.path("logSha256").asText())
                    || !RunAudit.digest(root.resolve("source-inputs.json")).equals(run.sourceSha256())
                    || !RunAudit.digest(root.resolve("profile.json")).equals(run.profileSha256()))
                throw new IllegalArgumentException("Original execution log, stable source and selected profile must agree");
            boolean live = args[0].startsWith("live-");
            List<Class<?>> classes = switch (args[0]) {
                case "mock-suite" -> MOCK;
                case "live-suite" -> LIVE;
                case "live-approved" -> List.of(LIVE.get(0));
                case "live-insufficient" -> List.of(LIVE.get(1));
                case "live-unknown" -> List.of(LIVE.get(2));
                default -> throw new IllegalArgumentException("Unsupported publication selection");
            };
            String selected = args[0].equals("mock-suite") ? EventuateComponentSuite.class.getName()
                    : args[0].equals("live-suite") ? EventuateLiveE2eSuite.class.getName() : classes.getFirst().getName();
            if (!run.selection().equals(selected)) throw new IllegalArgumentException("Independent native selection differs");
            List<Path> receipts;
            try (var files = Files.list(root.resolve("reports"))) { receipts = files.filter(path -> path.toString().endsWith(".run.json")).toList(); }
            if (receipts.size() != 1) throw new IllegalArgumentException("Exactly one report owner receipt required");
            var captured = RunAudit.json().readValue(receipts.getFirst().toFile(), RunAudit.Receipt.class);
            var cases = classes.stream().map(EventuatePublicationCommand::identity).collect(java.util.stream.Collectors.toSet());
            var xml = classes.stream().map(type -> root.resolve("native/TEST-" + type.getName() + ".xml")).toList();
            var expected = new java.util.LinkedHashMap<Case, PublicationGate.ApplicationExpectation>();
            ReportArtifactProfile profile;
            if (live) {
                var scenarios = new java.util.ArrayList<ReportArtifactProfile.Scenario>();
                for (var type : classes) {
                    boolean approved = type == LIVE.get(0), unknown = type == LIVE.get(2);
                    expected.put(identity(type), new PublicationGate.ApplicationExpectation(approved ? "APPROVED" : "REJECTED",
                            approved ? null : unknown ? "UNKNOWN_CUSTOMER" : "INSUFFICIENT_CREDIT", unknown ? 0 : 1, approved ? 1 : 0));
                    var invocation = captured.invocations().stream().filter(value -> value.className().equals(type.getName())).findFirst().orElseThrow();
                    var method = java.util.Arrays.stream(type.getDeclaredMethods()).filter(value -> value.isAnnotationPresent(org.junit.jupiter.api.Test.class)).findFirst().orElseThrow();
                    String title = method.getAnnotation(org.junit.jupiter.api.DisplayName.class).value();
                    scenarios.add(LiveExpectedProfiles.scenario(type.getSimpleName(), title, invocation, approved));
                }
                profile = new ReportArtifactProfile(ReportArtifactProfile.Renderer.valueOf(run.renderer()), scenarios);
            } else profile = EventuateExpectedProfiles.expected(run.renderer(), EventuateComponentSuite.class, "none");
            var verdict = PublicationGate.verify(receipts.getFirst(), xml, run, cases, profile, execution.path("exitCode").intValue(), expected);
            qualified = verdict;
            RunAudit.json().writerWithDefaultPrettyPrinter().writeValue(root.resolve("publication-gate.json").toFile(), verdict);
            System.out.println(RunAudit.json().writeValueAsString(verdict));
            if (verdict.accepted()) {
                if (!args[2].equals("-")) PublicDossier.publish(receipts.getFirst(), xml, Path.of(args[2]), verdict);
                exit = 0;
            }
        } catch (Exception failure) {
            var refusal = Map.of("publication", "BLOCKED", "application", qualified == null ? "UNVERIFIED" : qualified.application(),
                    "reason", failure.getClass().getName());
            RunAudit.json().writeValue(root.resolve(qualified == null ? "publication-gate.json" : "publication-delivery.json").toFile(), refusal);
            System.out.println(RunAudit.json().writeValueAsString(refusal));
        }
        if (exit != 0) System.exit(exit);
    }
    private static Case identity(Class<?> type) {
        var methods = java.util.Arrays.stream(type.getDeclaredMethods()).filter(method -> method.isAnnotationPresent(org.junit.jupiter.api.Test.class)).toList();
        if (methods.size() != 1) throw new IllegalArgumentException("One explicit native method per selected class required");
        var method = methods.getFirst();
        String parameters = java.util.Arrays.stream(method.getParameterTypes()).map(Class::getSimpleName).collect(java.util.stream.Collectors.joining(", "));
        return new Case(type.getName(), method.getName() + (parameters.isEmpty() ? "" : "(" + parameters + ")"));
    }
}
