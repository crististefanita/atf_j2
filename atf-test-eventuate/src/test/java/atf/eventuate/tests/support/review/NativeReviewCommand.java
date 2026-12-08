package atf.eventuate.tests.support.review;

import atf.eventuate.review.CapturedEvidenceReview;
import atf.eventuate.tests.component.EventuateApiContractComponentTest;
import atf.eventuate.tests.component.EventuateConvergenceComponentTest;
import atf.eventuate.tests.component.EventuateMessageEvidenceComponentTest;
import atf.eventuate.tests.suites.EventuateComponentSuite;
import atf.eventuate.tests.support.acceptance.profile.EventuateExpectedProfiles;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Test adapter selects existing independent case profiles; it never invokes a test body. */
public final class NativeReviewCommand {
    private static final Map<String, Class<?>> CASES = Map.of(
            "api", EventuateApiContractComponentTest.class,
            "convergence", EventuateConvergenceComponentTest.class,
            "message", EventuateMessageEvidenceComponentTest.class,
            "suite", EventuateComponentSuite.class);
    private NativeReviewCommand() { }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Expected one original evidence directory");
        CapturedEvidenceReview.Result result;
        try { result = verify(Path.of(args[0])); }
        catch (Exception failure) {
            System.err.println("REVIEW-INPUT: " + failure.getClass().getName());
            result = new CapturedEvidenceReview.Result("BLOCKED", CapturedEvidenceReview.SCOPE, 0, 0,
                    List.of("REVIEW-INPUT: " + failure.getClass().getName()));
        }
        System.out.println(new ObjectMapper().writeValueAsString(Map.of(
                "scope", result.scope(), "result", result)));
        if (!result.status().equals("PASS")) System.exit(1);
    }

    public static CapturedEvidenceReview.Result verify(Path evidence) throws Exception {
        var bundle = CapturedEvidenceReview.bundle(evidence);
        var selection = bundle.path("selection");
        String selected = CapturedEvidenceReview.required(selection, "case");
        String probe = CapturedEvidenceReview.required(selection, "probe");
        String renderer = CapturedEvidenceReview.required(selection, "renderer");
        Class<?> type = CASES.get(selected);
        Set<String> probes = switch (selected) {
            case "api" -> Set.of("none", "late-mismatch", "wrong-identity");
            case "message" -> Set.of("none", "duplicate-effect");
            default -> Set.of("none");
        };
        if (type == null || !probes.contains(probe) || !Set.of("EXTENT", "FALLBACK").contains(renderer))
            throw new IllegalArgumentException("REVIEW-SELECTION: unsupported case, renderer or intended probe");
        List<Class<?>> classes = selected.equals("suite")
                ? List.of(CASES.get("api"), CASES.get("convergence"), CASES.get("message")) : List.of(type);
        var expected = classes.stream().map(NativeReviewCommand::nativeCase).toList();
        var profile = EventuateExpectedProfiles.expected(renderer, type, probe);
        return CapturedEvidenceReview.verify(evidence, bundle, profile, expected, probe.equals("none") ? 0 : 1);
    }

    private static CapturedEvidenceReview.Case nativeCase(Class<?> type) {
        var methods = Arrays.stream(type.getDeclaredMethods()).filter(method -> method.isAnnotationPresent(Test.class)).toList();
        if (methods.size() != 1) throw new IllegalStateException("REVIEW-SELECTION: one explicit native method per component required");
        var method = methods.getFirst();
        String parameters = Arrays.stream(method.getParameterTypes()).map(Class::getSimpleName)
                .collect(java.util.stream.Collectors.joining(", "));
        String nativeName = method.getName() + (method.getParameterCount() == 0 ? "" : "(" + parameters + ")");
        return new CapturedEvidenceReview.Case(type.getName(), nativeName);
    }
}
