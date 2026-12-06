package atf.j2.governance;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;
@AtfComponentTest
public class J2DocumentationGovernanceTest {
    private static final String STRATEGY = "docs/ATF_TestingStrategy.md";
    private static final String SAGA_SCOPE = "| E2E | `NOT RUN` |";

    @Test void declaresCanonicalStrategyAndUnrunSaga() throws Exception {
        requireStrategy(J2Project.root());
    }

    @Test void missingStrategyBrokenRouteAndUnsupportedSagaPassAreRejected(@TempDir Path root) throws Exception {
        Files.createDirectory(root.resolve("docs"));
        Files.writeString(root.resolve("README.md"), "[Strategy](" + STRATEGY + ")\n");
        Path strategy = root.resolve(STRATEGY);
        assertTrue(assertThrows(AssertionError.class, () -> requireStrategy(root)).getMessage().contains("DOC-STRATEGY-PATH"));
        Files.writeString(strategy, "| E2E | PASS | Unsupported result |\n");
        assertTrue(assertThrows(AssertionError.class, () -> requireStrategy(root)).getMessage().contains("DOC-STRATEGY-SCOPE"));
        Files.writeString(strategy, SAGA_SCOPE + " Scope only |\n");
        requireStrategy(root);
        Files.writeString(root.resolve("README.md"), "# Missing strategy link\n");
        assertTrue(assertThrows(AssertionError.class, () -> requireStrategy(root)).getMessage().contains("DOC-STRATEGY-LINK"));
    }

    private static void requireStrategy(Path root) throws Exception {
        Path strategy = root.resolve(STRATEGY);
        assertTrue(Files.isRegularFile(strategy), "DOC-STRATEGY-PATH: publish " + STRATEGY);
        assertTrue(Files.readString(root.resolve("README.md")).contains("](" + STRATEGY + ")"),
                "DOC-STRATEGY-LINK: link the canonical strategy from README.md");
        var sagaRows = Files.readAllLines(strategy).stream().filter(line -> line.startsWith("| E2E |")).toList();
        assertEquals(1, sagaRows.size(),
                "DOC-STRATEGY-SCOPE: publish one saga status");
        assertTrue(sagaRows.getFirst().startsWith(SAGA_SCOPE),
                "DOC-STRATEGY-SCOPE: a complete saga needs new native proof");
    }

    @Test void keepsMarkdownTargetsRealAndDiagramsExplained() throws Exception {
        Path root = J2Project.root();
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".md") && !path.toString().contains("target") && !path.toString().contains(".git")).toList()) {
                String text = Files.readString(file);
                assertFalse(text.contains("\uFFFD"), file.toString());
                String prose = text.replaceAll("(?s)```.*?```", "");
                var links = Pattern.compile("!?\\[[^\\]]*]\\(([^)]+)\\)").matcher(prose);
                while (links.find()) {
                    String target = links.group(1).split("#", 2)[0];
                    if (target.isEmpty() || target.contains("://") || target.startsWith("mailto:")) continue;
                    assertTrue(Files.exists(file.getParent().resolve(java.net.URLDecoder.decode(target, java.nio.charset.StandardCharsets.UTF_8)).normalize()), file + " -> " + target);
                }
                var diagrams = Pattern.compile("(?s)```mermaid\\R(.*?)```\\s*(.*)").matcher(text);
                while (diagrams.find()) {
                    assertTrue(diagrams.group(1).contains("%%{init:"), file.toString());
                    assertTrue(diagrams.group(2).startsWith("<details>"), "Diagram needs its adjacent legend: " + file);
                }
            }
        }
    }
    @Test void documentsTheActualDeploymentAndLibraryOwner() throws Exception {
        Path root = J2Project.root();
        String architecture = Files.readString(root.resolve("docs/ATF_Architecture.md"));
        assertTrue(architecture.contains("exact cele " + J2Project.MODULES.size() + " module"));
        String atlas = Files.readString(root.resolve("docs/ATF_Context_Atlas.md"));
        assertTrue(atlas.contains("demo2") && atlas.contains("atf_j0") && atlas.contains("MOCK"));
    }
}
