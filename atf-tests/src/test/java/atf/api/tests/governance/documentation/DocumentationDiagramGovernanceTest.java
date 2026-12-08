package atf.api.tests.governance.documentation;

import atf.testkit.AtfComponentTest;
import atf.api.tests.governance.documentation.legend.DiagramLegendRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;

/** Checks the stable visual contract of Mermaid diagrams embedded in README files. */
@AtfComponentTest
public class DocumentationDiagramGovernanceTest {
    @Test
    void nonRootReadmeDiagramsKeepTheDocumentedVisualContract() throws Exception {
        Path root = locateProjectRoot();
        List<DocumentationGovernanceSupport.Violation> violations = new java.util.ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(Files::isRegularFile)
                    .filter(path -> DocumentationGovernanceSupport.isGovernedMarkdown(root, path))
                    .forEach(path -> validate(path, root, violations));
        }

        DocumentationGovernanceSupport.assertNoViolations("README diagram governance", violations);
    }

    @Test
    void bothFenceStylesRequireLabelsAndAnAdjacentLegend(@TempDir Path root) throws Exception {
        Path file = root.resolve("guide.md");
        for (String marker : List.of("```", "~~~", "````", "~~~~")) {
            Files.writeString(file, marker + "mermaid\nflowchart LR\n A --> B\n" + marker + "\n");
            var violations = new java.util.ArrayList<DocumentationGovernanceSupport.Violation>();
            validate(file, root, violations);
            assertTrue(violations.stream().anyMatch(v -> v.code().equals("DOC-DIAG-EDGE")), marker);
            assertTrue(violations.stream().anyMatch(v -> v.code().equals("DOC-DIAG-LEGEND")), marker);
            Files.writeString(file, marker + "mermaid\nflowchart LR\n A -->|checks| B\n" + marker + "\n\n"
                    + "<details>\n<summary>Legend — boundary</summary>\n\n- One observed contract.\n</details>\n");
            violations.clear();
            validate(file, root, violations);
            assertEquals(List.of(), violations, marker);
        }
    }

    @Test
    void literalNestedExamplesDoNotBecomeDiagramsAndShortClosuresDoNotTerminateThem(
            @TempDir Path root) throws Exception {
        Path file = root.resolve("guide.md");
        Files.writeString(file, "````text\n~~~mermaid\nA --> B\n~~~\n````\n");
        var violations = new java.util.ArrayList<DocumentationGovernanceSupport.Violation>();
        validate(file, root, violations);
        assertEquals(List.of(), violations);
        Files.writeString(file, "~~~~mermaid\nflowchart LR\n A -->|checks| B\n~~~\n");
        validate(file, root, violations);
        assertTrue(violations.stream().anyMatch(v -> v.code().equals("DOC-DIAG-FENCE")));
    }

    @Test
    void legendStructureRejectsIndependentInvalidFormsAndAdmitsRepairs(@TempDir Path root) throws Exception {
        String valid = "<details>\n<summary>Legend — boundary</summary>\n\n- The owner checks the boundary.\n\n</details>\n";
        for (String invalid : List.of(valid.replace("<details>", "<details open>"),
                valid.replace("- The owner checks the boundary.", "A free paragraph."),
                valid.replace("- The owner checks the boundary.", "| Owner | Boundary |\n|---|---|\n| A | B |"),
                valid.replace("- The owner checks the boundary.", "- A boundary.\n\nA detached paragraph."),
                valid.replace("- The owner checks the boundary.", "- A boundary.\n\n<details>\n<summary>More</summary>\nHidden prose.\n</details>"),
                valid.replace("- The owner checks the boundary.", "### Hidden heading\n- A boundary."),
                valid.replace("- The owner checks the boundary.", "```text\n- A fake bullet.\n```"),
                valid.replace("- The owner checks the boundary.", "1. An ordered item."),
                valid.replace("- The owner checks the boundary.", "- "),
                valid.replace("- The owner checks the boundary.", "- A boundary.\n  1. A nested procedure."),
                valid.replace("- The owner checks the boundary.", "- A boundary.\n".repeat(9)))) {
            Path file = root.resolve("README.md");
            Files.writeString(file, invalid);
            assertTrue(!DiagramLegendRules.validate(Files.readAllLines(file), root, file).isEmpty(), invalid);
            Files.writeString(file, valid);
            assertEquals(List.of(), DiagramLegendRules.validate(Files.readAllLines(file), root, file));
        }
    }

    @Test
    void legendDensityHasExplicitBoundariesAndIndependentRepairs(@TempDir Path root) {
        Path file = root.resolve("README.md");
        for (String invalid : List.of("First. Second. Third.", "word ".repeat(51))) {
            var failures = DiagramLegendRules.validate(legend(invalid), root, file);
            assertTrue(failures.stream().anyMatch(v -> v.code().equals("DOC-LEGEND-DENSE")));
            assertTrue(failures.stream().allMatch(v -> v.line() > 0 && !v.fix().isBlank()));
            assertEquals(List.of(), DiagramLegendRules.validate(legend("First. Second."), root, file));
            assertEquals(List.of(), DiagramLegendRules.validate(legend("word ".repeat(50)), root, file));
        }
        assertEquals(List.of(), DiagramLegendRules.validate(legend("Use `a.b.C` with [the owner](https://example.test/a.b)."), root, file));
    }

    @Test
    void literalExamplesCannotHideOrSatisfyARealLegend(@TempDir Path root) {
        Path file = root.resolve("README.md");
        for (String marker : List.of("```", "~~~", "````", "~~~~")) {
            var literal = new java.util.ArrayList<>(List.of(marker + "text"));
            literal.addAll(legend("A literal boundary."));
            literal.add(marker);
            assertEquals(List.of(), DiagramLegendRules.validate(literal, root, file));
            literal.addAll(legend("A real boundary."));
            literal.addAll(legend("First. Second. Third."));
            assertTrue(DiagramLegendRules.validate(literal, root, file).stream().anyMatch(v -> v.code().equals("DOC-LEGEND-DENSE")));
            literal.set(literal.size() - 3, "- An independently repaired boundary.");
            assertEquals(List.of(), DiagramLegendRules.validate(literal, root, file));
        }
    }

    @Test
    void wrappedBulletsAndSupportingTablesKeepTheirBoundaries(@TempDir Path root) {
        Path file = root.resolve("README.md");
        var valid = legend("The owner checks\n  the boundary.\n\n  The reader checks the result.\n\n| Owner | Rule |\n|---|---|\n| A | B |");
        assertEquals(List.of(), DiagramLegendRules.validate(valid, root, file));
        var invalid = legend("The owner checks a boundary.\n\nA detached paragraph.");
        assertTrue(DiagramLegendRules.validate(invalid, root, file).stream().anyMatch(v -> v.code().equals("DOC-LEGEND-SCHEMATIC")));
        assertEquals(List.of(), DiagramLegendRules.validate(legend("The owner checks a boundary."), root, file));
    }

    @Test
    void nonLegendDisclosuresMayMentionLegendsWithoutBecomingOne(@TempDir Path root) throws Exception {
        Path file = root.resolve("README.md");
        for (String title : List.of("Verified control — schematic diagram legends", "Details about a legend", "Legendary examples")) {
            var technical = new java.util.ArrayList<>(List.of("<details>", "<summary>" + title + "</summary>",
                    "", "A technical explanation.", "", "</details>"));
            assertEquals(List.of(), DiagramLegendRules.validate(technical, root, file), title);
            String diagram = "```mermaid\nflowchart LR\n A -->|checks| B\n```\n\n";
            Files.writeString(file, diagram + String.join("\n", technical));
            var misplaced = new java.util.ArrayList<DocumentationGovernanceSupport.Violation>();
            validate(file, root, misplaced);
            assertTrue(misplaced.stream().anyMatch(v -> v.code().equals("DOC-DIAG-LEGEND")), title);
            Files.writeString(file, diagram + String.join("\n", legend("The owner checks its boundary.")));
            misplaced.clear();
            validate(file, root, misplaced);
            assertEquals(List.of(), misplaced, title);
            technical.addAll(legend("First. Second. Third."));
            assertTrue(DiagramLegendRules.validate(technical, root, file).stream().anyMatch(v -> v.code().equals("DOC-LEGEND-DENSE")));
            technical.set(technical.size() - 3, "- The real legend explains its boundary.");
            assertEquals(List.of(), DiagramLegendRules.validate(technical, root, file), title);
        }
        assertTrue(DiagramLegendRules.validate(legend("First. Second. Third.").stream()
                .map(line -> line.replace("Legend —", "Legendă —")).toList(), root, file).stream()
                .anyMatch(v -> v.code().equals("DOC-LEGEND-DENSE")));
    }

    private static List<String> legend(String bullet) {
        return ("<details>\n<summary>Legend — boundary</summary>\n\n- " + bullet + "\n\n</details>\n").lines().toList();
    }

    static void validate(Path path, Path root,
                         List<DocumentationGovernanceSupport.Violation> violations) {
        DocumentationGovernanceSupport.validateShared(path, root, violations,
                DocumentationGovernanceSupport.visualProfile(),
                atf.governance.documentation.DocumentationGovernance.Rule.DIAGRAM);
    }
}
