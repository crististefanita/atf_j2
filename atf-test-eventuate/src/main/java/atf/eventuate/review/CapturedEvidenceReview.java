package atf.eventuate.review;

import atf.reporting.artifact.ReportArtifactInspector;
import atf.reporting.artifact.ReportArtifactProfile;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

/** Read-only agreement between a case-owned profile, captured HTML and original native XML. */
public final class CapturedEvidenceReview {
    public static final String SCOPE = "CAPTURED_EVIDENCE_ONLY";
    private static final ObjectMapper JSON = new ObjectMapper().enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    public record Case(String className, String methodName) {
        public Case {
            if (className == null || className.isBlank() || methodName == null || methodName.isBlank())
                throw new IllegalArgumentException("REVIEW-SELECTION: complete native identity required");
        }
    }
    public record Result(String status, String scope, int nativeTests, int nativeFailures, List<String> findings) {
        public Result {
            findings = List.copyOf(findings);
            if (!Set.of("PASS", "BLOCKED").contains(status) || !SCOPE.equals(scope) || nativeTests < 0
                    || nativeFailures < 0 || nativeFailures > nativeTests
                    || status.equals("PASS") && (nativeTests == 0 || !findings.isEmpty()))
                throw new IllegalArgumentException("REVIEW-RESULT: consistent scoped native outcome required");
        }
    }
    private CapturedEvidenceReview() { }

    public static JsonNode bundle(Path directory) throws Exception {
        Path file = directory.resolve("bundle.json");
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || Files.size(file) > 65536)
            throw new IllegalArgumentException("REVIEW-BUNDLE: bounded regular bundle.json required");
        var bundle = JSON.readTree(file.toFile());
        keys(bundle, Set.of("schemaVersion", "selection", "html", "junit"));
        if (!bundle.path("schemaVersion").isIntegralNumber() || !bundle.path("schemaVersion").canConvertToInt()
                || bundle.path("schemaVersion").intValue() != 1)
            throw new IllegalArgumentException("REVIEW-BUNDLE: schemaVersion 1 required");
        keys(bundle.path("selection"), Set.of("case", "renderer", "probe"));
        return bundle;
    }

    public static Result verify(Path directory, JsonNode bundle, ReportArtifactProfile profile,
                                List<Case> expected, int expectedFailures) throws Exception {
        if (expected.isEmpty() || expected.stream().distinct().count() != expected.size()
                || expectedFailures < 0 || expectedFailures > expected.size())
            throw new IllegalArgumentException("REVIEW-SELECTION: explicit unique native cases required");
        Path root = directory.toRealPath();
        Path html = original(root, bundle.path("html"), 64L * 1024 * 1024);
        var nativeFiles = bundle.path("junit");
        if (!nativeFiles.isArray() || nativeFiles.isEmpty() || nativeFiles.size() > 16)
            throw new IllegalArgumentException("REVIEW-NATIVE-XML: nonempty bounded original file list required");
        var findings = new ArrayList<String>();
        var observed = new ArrayList<Case>();
        var unique = new java.util.HashSet<Path>();
        int failures = 0;
        for (var input : nativeFiles) {
            Path xml = original(root, input, 8L * 1024 * 1024);
            if (!unique.add(xml.toRealPath())) throw new IllegalArgumentException("REVIEW-NATIVE-XML: duplicate original file");
            var nativeResult = nativeXml(xml);
            findings.addAll(nativeResult.findings());
            observed.addAll(nativeResult.observed());
            failures += nativeResult.failures();
        }
        if (observed.size() != expected.size() || observed.stream().distinct().count() != observed.size()
                || !Set.copyOf(observed).equals(Set.copyOf(expected))) findings.add("REVIEW-NATIVE-IDENTITY");
        if (failures != expectedFailures) findings.add("REVIEW-NATIVE-OUTCOME expected=" + expectedFailures + " observed=" + failures);
        var inspection = ReportArtifactInspector.inspect(html, profile);
        if (!inspection.isCompliant()) {
            findings.add("REVIEW-ARTIFACT-PROFILE");
            findings.addAll(inspection.violations());
        }
        return new Result(findings.isEmpty() ? "PASS" : "BLOCKED", SCOPE, observed.size(), failures, findings);
    }

    public record NativeCases(List<Case> observed, int failures, List<String> findings,
                              java.util.Map<String, String> properties, java.util.Map<Case, String> outcomes) { }

    public static NativeCases nativeXml(Path xml) throws Exception {
        if (!Files.isRegularFile(xml, LinkOption.NOFOLLOW_LINKS) || Files.size(xml) > 8L * 1024 * 1024)
            throw new IllegalArgumentException("REVIEW-NATIVE-XML: bounded regular original required");
        var findings = new ArrayList<String>();
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        var document = factory.newDocumentBuilder().parse(xml.toFile());
        if (!Set.of("testsuite", "testsuites").contains(document.getDocumentElement().getTagName()))
            throw new IllegalArgumentException("REVIEW-NATIVE-XML: original suite document required");
        var suites = document.getElementsByTagName("testsuite");
        if (suites.getLength() == 0) findings.add("REVIEW-NATIVE-SUITE");
        for (int index = 0; index < suites.getLength(); index++) {
            var suite = (Element) suites.item(index);
            var populations = java.util.Map.of("tests", "testcase", "failures", "failure", "errors", "error", "skipped", "skipped");
            for (var entry : populations.entrySet()) {
                String declared = suite.getAttribute(entry.getKey());
                if (!declared.matches("[0-9]+") || !declared.equals(Integer.toString(suite.getElementsByTagName(entry.getValue()).getLength())))
                    findings.add("REVIEW-NATIVE-TOTAL " + entry.getKey());
            }
        }
        var cases = document.getElementsByTagName("testcase");
        var properties = new java.util.LinkedHashMap<String, String>();
        var nodes = document.getElementsByTagName("property");
        for (int index = 0; index < nodes.getLength(); index++) {
            var property = (Element) nodes.item(index);
            String previous = properties.put(property.getAttribute("name"), property.getAttribute("value"));
            if (previous != null) findings.add("REVIEW-NATIVE-DUPLICATE-PROPERTY");
        }
        var outcomes = new java.util.LinkedHashMap<Case, String>();
        for (String outcome : List.of("failure", "error", "skipped")) {
            var outcomeNodes = document.getElementsByTagName(outcome);
            for (int index = 0; index < outcomeNodes.getLength(); index++)
                if (!(outcomeNodes.item(index).getParentNode() instanceof Element owner) || !owner.getTagName().equals("testcase"))
                    findings.add("REVIEW-NATIVE-OUTCOME-OWNER");
        }
        var observed = new ArrayList<Case>();
        int failures = 0;
        for (int index = 0; index < cases.getLength(); index++) {
            var item = (Element) cases.item(index);
            if (!(item.getParentNode() instanceof Element owner) || !owner.getTagName().equals("testsuite"))
                findings.add("REVIEW-NATIVE-CASE-OWNER");
            observed.add(new Case(item.getAttribute("classname"), item.getAttribute("name")));
            int skipped = item.getElementsByTagName("skipped").getLength();
            int failed = item.getElementsByTagName("failure").getLength() + item.getElementsByTagName("error").getLength();
            if (skipped > 0) findings.add("REVIEW-NATIVE-SKIP");
            if (failed + skipped > 1) findings.add("REVIEW-NATIVE-MULTIPLE-OUTCOMES");
            if (failed > 0) failures++;
            var identity = observed.getLast();
            if (outcomes.put(identity, skipped > 0 ? "SKIP" : failed > 0 ? "FAIL" : "PASS") != null)
                findings.add("REVIEW-NATIVE-DUPLICATE-IDENTITY");
        }
        return new NativeCases(List.copyOf(observed), failures, List.copyOf(findings), java.util.Map.copyOf(properties), java.util.Map.copyOf(outcomes));
    }

    private static Path original(Path root, JsonNode record, long limit) throws Exception {
        keys(record, Set.of("path", "sha256"));
        String name = required(record, "path"), digest = required(record, "sha256");
        Path relative = Path.of(name);
        if (relative.isAbsolute() || name.contains("\\") || name.contains(":") || name.startsWith("../")
                || !relative.normalize().toString().replace('\\', '/').equals(name) || !digest.matches("[a-f0-9]{64}"))
            throw new IllegalArgumentException("REVIEW-ORIGINAL: normalized local path and SHA-256 required");
        Path file = root.resolve(relative);
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || !file.toRealPath().startsWith(root)
                || Files.size(file) > limit) throw new IllegalArgumentException("REVIEW-ORIGINAL: bounded regular evidence required");
        var hash = MessageDigest.getInstance("SHA-256");
        try (var input = Files.newInputStream(file)) {
            byte[] buffer = new byte[65536];
            for (int read; (read = input.read(buffer)) != -1;) hash.update(buffer, 0, read);
        }
        if (!HexFormat.of().formatHex(hash.digest()).equals(digest)) throw new IllegalArgumentException("REVIEW-ORIGINAL-HASH");
        return file;
    }

    public static String required(JsonNode object, String field) {
        var value = object.get(field);
        if (value == null || !value.isTextual() || value.textValue().isBlank())
            throw new IllegalArgumentException("REVIEW-BUNDLE: nonempty " + field + " required");
        return value.textValue();
    }

    private static void keys(JsonNode node, Set<String> expected) {
        if (node == null || !node.isObject() || node.size() != expected.size())
            throw new IllegalArgumentException("REVIEW-BUNDLE: exact schema required");
        node.fieldNames().forEachRemaining(name -> {
            if (!expected.contains(name)) throw new IllegalArgumentException("REVIEW-BUNDLE: unknown field " + name);
        });
    }
}
