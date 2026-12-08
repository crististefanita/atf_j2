package atf.api.tests.governance.documentation;

import atf.testkit.AtfComponentTest;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;

/** Keeps project documentation relocatable and free of machine-specific paths. */
@AtfComponentTest
public class DynamicPathDocumentationArchitectureTest {
    private static final List<String> IGNORED_DIRECTORY_NAMES = List.of(
            ".git", "target", "artifacts", ".idea", "migration-copy-rejected",
            "migration-quarantine");

    @Test
    void markdownAndReadmesDoNotPublishMachineSpecificAbsolutePaths() throws Exception {
        Path root = locateProjectRoot();
        List<DocumentationGovernanceSupport.Violation> violations = new java.util.ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(Files::isRegularFile)
                    .filter(this::isDocumentation)
                    .forEach(path -> validatePaths(path, root, violations));
        }
        DocumentationGovernanceSupport.assertNoViolations("documentation relocatability", violations);
    }

    @Test
    void markdownAndReadmesDoNotPublishConcreteGeneratedReportNames() throws Exception {
        Path root = locateProjectRoot();
        List<DocumentationGovernanceSupport.Violation> violations = new java.util.ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(Files::isRegularFile)
                    .filter(this::isDocumentation)
                    .forEach(path -> validateGeneratedReportNames(path, root, violations));
        }
        DocumentationGovernanceSupport.assertNoViolations("generated report names in documentation", violations);
    }

    private boolean isDocumentation(Path path) {
        for (Path part : path) {
            if (IGNORED_DIRECTORY_NAMES.contains(part.toString())) return false;
        }
        String name = path.getFileName().toString();
        return name.equalsIgnoreCase("README.md")
                || (name.endsWith(".md") && path.toString().contains("docs"));
    }

    static void validatePaths(Path path, Path root,
            List<DocumentationGovernanceSupport.Violation> violations) {
        DocumentationGovernanceSupport.validateShared(path, root, violations,
                DocumentationGovernanceSupport.visualProfile(),
                atf.governance.documentation.DocumentationGovernance.Rule.PATHS);
    }

    static void validateGeneratedReportNames(Path path, Path root,
            List<DocumentationGovernanceSupport.Violation> violations) {
        DocumentationGovernanceSupport.validateShared(path, root, violations,
                DocumentationGovernanceSupport.visualProfile(),
                atf.governance.documentation.DocumentationGovernance.Rule.ARTIFACT_NAMES);
    }
}
