package atf.api.tests.governance.documentation.structure;

import atf.api.tests.governance.documentation.DocumentationGovernanceSupport;

import atf.api.tests.governance.documentation.language.DocumentationLanguagePolicy;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;

/** Checks the minimum readable shape shared by every owner README. */
@AtfComponentTest
public class DocumentationReadmeStructureGovernanceTest {
    @Test
    void acceptsTheOrientationHeadingInBothDocumentationLocales() {
        assertTrue(isOrientationHeading("## Pe scurt", "ro"));
        assertTrue(isOrientationHeading("## At a glance", "en"));
        assertFalse(isOrientationHeading("## At a glance", "ro"));
        assertFalse(isOrientationHeading("## Purpose", "en"));
    }

    @Test
    void ownerReadmesKeepAReadableStableShape() throws Exception {
        Path root = locateProjectRoot();
        List<DocumentationGovernanceSupport.Violation> violations = new ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(DocumentationGovernanceSupport::isReadme)
                    .forEach(path -> validate(path, root, violations));
        }
        DocumentationGovernanceSupport.assertNoViolations("README structure governance", violations);
    }

    public static void validate(Path path, Path root,
                         List<DocumentationGovernanceSupport.Violation> violations) {
        try {
            String language = DocumentationLanguagePolicy.read(root);
            boolean owner = !path.toAbsolutePath().normalize().equals(root.resolve("README.md").toAbsolutePath().normalize());
            var profile = new atf.governance.documentation.DocumentationProfile(language,
                    List.of(DocumentationLanguagePolicy.orientationHeading(language)), owner, true);
            DocumentationGovernanceSupport.validateShared(path, root, violations, profile,
                    atf.governance.documentation.DocumentationGovernance.Rule.STRUCTURE,
                    atf.governance.documentation.DocumentationGovernance.Rule.LINKS);
        } catch (Exception error) {
            violations.add(DocumentationGovernanceSupport.violation("DOC-READ", root, path, 1,
                    "README policy could not be read: " + error.getMessage(),
                    "native governance requires an explicit documentation language",
                    "restore the branch-local governance policy before changing content"));
        }
    }

    private static boolean isOrientationHeading(String line, String language) {
        Path root = Path.of("").toAbsolutePath().normalize();
        var profile = new atf.governance.documentation.DocumentationProfile(language,
                List.of(DocumentationLanguagePolicy.orientationHeading(language)), true, false);
        return atf.governance.documentation.DocumentationGovernance.validate(root, root.resolve("README.md"),
                List.of("# Orientation", line), profile,
                atf.governance.documentation.DocumentationGovernance.Rule.STRUCTURE)
                .stream().noneMatch(item -> item.code().equals("DOC-README-OVERALL"));
    }

    public static void inspectLocalLinks(Path file, Path root, List<String> lines,
            List<DocumentationGovernanceSupport.Violation> violations) {
        violations.addAll(DocumentationGovernanceSupport.localViolations(
                atf.governance.documentation.DocumentationGovernance.validate(root, file, lines,
                        atf.governance.documentation.DocumentationProfile.defaults("en"),
                        atf.governance.documentation.DocumentationGovernance.Rule.LINKS)));
    }
}
