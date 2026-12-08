package atf.eventuate.publication;

import atf.eventuate.review.CapturedEvidenceReview;
import atf.eventuate.review.CapturedEvidenceReview.Case;
import atf.reporting.artifact.ReportArtifactInspector;
import atf.reporting.artifact.ReportArtifactProfile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Fail-closed consumer qualification. Native outcome, report audit and publication remain separate verdicts. */
public final class PublicationGate {
    public record ApplicationExpectation(String state, String reason, int customerPosts, int reservations) { }
    public record Binding(RunIdentity run, String receiptSha256, String htmlSha256, Map<String, String> nativeXml) {
        public Binding { nativeXml = Map.copyOf(nativeXml); }
    }
    public record Result(String nativeVerdict, String reportAudit, String publication, String application,
                         int tests, int failures, List<String> findings, Binding binding) {
        public Result { findings = List.copyOf(findings); }
        public boolean accepted() { return publication.equals("READY"); }
    }
    private PublicationGate() { }
    public static Result verify(Path privateReceipt, List<Path> nativeXml, RunIdentity expected, Set<Case> cases,
            ReportArtifactProfile profile, int processExit, Map<Case, ApplicationExpectation> application) {
        var findings = new ArrayList<String>();
        var observed = new java.util.LinkedHashMap<Case, String>();
        var nativeHashes = new java.util.LinkedHashMap<String, String>();
        String receiptHash = "", htmlHash = "";
        int failures = 0; String nativeVerdict = "UNAVAILABLE", reportAudit = "FAIL", app = application.isEmpty() ? "NOT_APPLICABLE" : "UNVERIFIED";
        try {
            if (!expected.qualified() || cases.isEmpty() || nativeXml.isEmpty() || nativeXml.size() > 16)
                throw new IllegalArgumentException("PUBLICATION-INPUT");
            var unique = new java.util.HashSet<Path>();
            for (var file : nativeXml) {
                if (!unique.add(file.toRealPath())) throw new IllegalArgumentException("PUBLICATION-DUPLICATE-XML");
                if (nativeHashes.put(file.getFileName().toString(), RunAudit.digest(file)) != null)
                    throw new IllegalArgumentException("PUBLICATION-AMBIGUOUS-XML-NAME");
                var actual = CapturedEvidenceReview.nativeXml(file);
                findings.addAll(actual.findings()); failures += actual.failures();
                for (var entry : actual.outcomes().entrySet()) if (observed.put(entry.getKey(), entry.getValue()) != null)
                    findings.add("PUBLICATION-DUPLICATE-CASE");
                for (var entry : properties(expected).entrySet())
                    if (!entry.getValue().equals(actual.properties().get(entry.getKey()))) findings.add("PUBLICATION-NATIVE-RUN-IDENTITY");
            }
            if (!observed.keySet().equals(cases) || observed.containsValue("SKIP")) findings.add("PUBLICATION-NATIVE-POPULATION");
            nativeVerdict = findings.isEmpty() ? (processExit == 0 && failures == 0 ? "PASS" : "FAIL") : "UNAVAILABLE";
            if (!nativeVerdict.equals("PASS")) findings.add("PUBLICATION-NATIVE-OUTCOME");
            if (!Files.isRegularFile(privateReceipt, java.nio.file.LinkOption.NOFOLLOW_LINKS) || Files.size(privateReceipt) > 64L * 1024 * 1024)
                throw new IllegalArgumentException("PUBLICATION-RECEIPT");
            var receipt = RunAudit.json().readValue(privateReceipt.toFile(), RunAudit.Receipt.class);
            receiptHash = RunAudit.digest(privateReceipt);
            if (receipt.schemaVersion() != 1 || !expected.equals(receipt.run())) findings.add("PUBLICATION-RECEIPT-IDENTITY");
            Path html = originalHtml(privateReceipt, receipt);
            htmlHash = receipt.htmlSha256();
            String markup = Files.readString(html);
            // Scenario tags are a supported, preserved public port in both selected renderers.
            var markers = Pattern.compile("atf-run-([a-f0-9-]{36})").matcher(markup);
            var identities = new java.util.HashSet<String>();
            while (markers.find()) identities.add(markers.group(1));
            if (!identities.equals(Set.of(expected.runId()))) findings.add("PUBLICATION-HTML-RUN-IDENTITY");
            var declared = new java.util.HashSet<Case>();
            for (var invocation : receipt.invocations()) {
                var identity = new Case(invocation.className(), invocation.method());
                if (!declared.add(identity)) findings.add("PUBLICATION-DUPLICATE-RECEIPT-CASE");
                if (!invocation.status().equals(observed.get(identity))) findings.add("PUBLICATION-VERDICT-DIVERGENCE");
            }
            if (!declared.equals(cases) || receipt.invocations().size() != cases.size()) findings.add("PUBLICATION-RECEIPT-POPULATION");
            boolean capturedIdentityValid = expected.equals(receipt.run()) && receipt.schemaVersion() == 1
                    && declared.equals(cases) && receipt.invocations().size() == cases.size()
                    && receipt.invocations().stream().allMatch(value -> value.status().equals(observed.get(new Case(value.className(), value.method()))));
            if (!application.isEmpty()) {
                boolean unready = receipt.invocations().stream().anyMatch(value -> value.readiness().isEmpty()
                        || !value.readiness().getLast().ready());
                boolean mutated = receipt.invocations().stream().anyMatch(value -> value.customerPosts() != 0 || value.orderPosts() != 0);
                app = unready && !mutated ? "NOT_RUN" : "RUN_FAILED";
                boolean applicationAgrees = application.keySet().equals(cases);
                if (!applicationAgrees) findings.add("PUBLICATION-APPLICATION-SELECTION");
                for (var invocation : receipt.invocations()) {
                    var expectation = application.get(new Case(invocation.className(), invocation.method()));
                    if (expectation == null || !LivePublicationFacts.agrees(invocation, expectation)) {
                        findings.add("PUBLICATION-APPLICATION-EVIDENCE");
                        applicationAgrees = false;
                    }
                }
                if (!capturedIdentityValid || nativeVerdict.equals("UNAVAILABLE")) app = "UNVERIFIED";
                else if (applicationAgrees && nativeVerdict.equals("PASS")) app = "PASS";
            } else if (receipt.invocations().stream().anyMatch(value -> !value.profile().equals("COMPONENT")))
                findings.add("PUBLICATION-SCOPE-MISMATCH");
            var inspection = ReportArtifactInspector.inspect(html, profile);
            reportAudit = inspection.isCompliant() ? "PASS" : "FAIL";
            if (!inspection.isCompliant()) {
                findings.add("PUBLICATION-INDEPENDENT-REPORT-PROFILE");
                inspection.violations().forEach(item -> findings.add("REPORT-PROFILE: " + item));
            }
            if (!htmlPrivacySafe(markup)) findings.add("PUBLICATION-PRIVATE-METADATA");
        } catch (Exception failure) { findings.add("PUBLICATION-INPUT-REFUSED:" + failure.getClass().getSimpleName()); }
        return new Result(nativeVerdict, reportAudit, findings.isEmpty() ? "READY" : "BLOCKED", app, observed.size(), failures, findings,
                new Binding(expected, receiptHash, htmlHash, nativeHashes));
    }
    public static Map<String, String> properties(RunIdentity run) {
        return Map.of("atf.eventuate.run.id", run.runId(), "atf.eventuate.revision", run.revision(),
                "atf.eventuate.source.sha256", run.sourceSha256(), "atf.eventuate.selection", run.selection(),
                "atf.eventuate.profile.sha256", run.profileSha256());
    }
    public static Path originalHtml(Path privateReceipt, RunAudit.Receipt receipt) throws Exception {
        if (!receipt.html().matches("[A-Za-z0-9_.-]+\\.html") || !receipt.htmlSha256().matches("[a-f0-9]{64}"))
            throw new IllegalArgumentException("PUBLICATION-HTML-PATH");
        Path root = privateReceipt.toAbsolutePath().normalize().getParent().toRealPath();
        Path html = root.resolve(receipt.html());
        if (!Files.isRegularFile(html, java.nio.file.LinkOption.NOFOLLOW_LINKS) || !html.toRealPath().startsWith(root)
                || Files.size(html) > 64L * 1024 * 1024 || !RunAudit.digest(html).equals(receipt.htmlSha256()))
            throw new IllegalArgumentException("PUBLICATION-HTML-IDENTITY");
        return html;
    }
    public static boolean privacySafe(String text) {
        String paths = "(?i)(?:[A-Z]:[\\\\/](?:Users|work|Temp|Windows)[\\\\/]|/home/|/Users/|192\\.168\\.\\d+\\.\\d+|"
                + "10\\.\\d+\\.\\d+\\.\\d+|172\\.(?:1[6-9]|2[0-9]|3[01])\\.\\d+\\.\\d+)";
        String secrets = "(?i)(?:password|authorization|access_token)\\s*[=:]\\s*(?!\\*|redacted)[A-Za-z0-9_-]{4,}";
        return !Pattern.compile(paths).matcher(text).find() && !Pattern.compile(secrets).matcher(text).find();
    }
    public static boolean htmlPrivacySafe(String html) throws java.io.IOException {
        return privacySafe(html.replace("\\\\", "\\")) && privacySafe(semanticText(html));
    }
    public static String semanticText(String html) throws java.io.IOException {
        var text = new StringBuilder();
        String content = html.replaceAll("(?is)<script\\b[^>]*>.*?</script\\s*>", "")
                .replaceAll("(?is)<style\\b[^>]*>.*?</style\\s*>", "");
        new javax.swing.text.html.parser.ParserDelegator().parse(new java.io.StringReader(content), new javax.swing.text.html.HTMLEditorKit.ParserCallback() {
            @Override public void handleText(char[] data, int position) { text.append(data).append(' '); }
        }, true);
        return text.toString();
    }
}
