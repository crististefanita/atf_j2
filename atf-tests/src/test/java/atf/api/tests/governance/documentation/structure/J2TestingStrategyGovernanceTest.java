package atf.api.tests.governance.documentation.structure;

import atf.governance.markdown.MarkdownSource;
import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.*;

/** Local canonical route and evidence policy; lexical Markdown parsing stays in the library. */
@AtfComponentTest
public class J2TestingStrategyGovernanceTest {
    private static final String ROUTE = "docs/ATF_TestingStrategy.md";
    private static final String OWNER = "<!-- atf:test-strategy-owner -->";

    @Test void canonicalStrategyHasOneOwnerAndTruthfulApplicationScope() throws Exception {
        requireStrategy(locateProjectRoot());
    }

    @Test void missingRouteDuplicateOwnerAndFalseSagaPassAreRejected(@TempDir Path root) throws Exception {
        Path strategy = root.resolve(ROUTE);
        Files.createDirectories(strategy.getParent());
        Files.writeString(root.resolve("README.md"), "[Strategy](" + ROUTE + ")");
        String content = "# Strategy\n" + OWNER + "\n| Application saga | NOT RUN | Requires actual application proof |\n";
        Files.writeString(strategy, content);
        requireStrategy(root);
        Files.delete(strategy);
        assertThrows(IllegalStateException.class, () -> requireStrategy(root));
        Files.writeString(strategy, content);
        requireStrategy(root);
        Path duplicate = strategy.resolveSibling("SecondStrategy.md");
        Files.writeString(duplicate, content);
        assertThrows(IllegalStateException.class, () -> requireStrategy(root));
        Files.delete(duplicate);
        requireStrategy(root);
        Files.writeString(strategy, content.replace("NOT RUN", "PASS"));
        assertThrows(IllegalStateException.class, () -> requireStrategy(root));
        Files.writeString(strategy, content);
        requireStrategy(root);
        Files.writeString(root.resolve("README.md"), "No canonical navigation");
        assertThrows(IllegalStateException.class, () -> requireStrategy(root));
    }

    private static void requireStrategy(Path root) throws Exception {
        Path file = root.resolve(ROUTE);
        if (!Files.isRegularFile(file) || !Files.readString(root.resolve("README.md")).contains("(" + ROUTE + ")"))
            throw new IllegalStateException("DOC-STRATEGY-ROUTE " + ROUTE);
        try (var files = Files.walk(root.resolve("docs"))) {
            long owners = 0;
            for (Path document : files.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".md")).toList()) {
                if (Files.readString(document).contains(OWNER)) owners++;
            }
            if (owners != 1 || !Files.readString(file).contains(OWNER))
                throw new IllegalStateException("DOC-STRATEGY-OWNER count=" + owners);
        }
        var claims = MarkdownSource.parse(Files.readString(file)).visibleLines().stream()
                .filter(line -> line.matches("\\| (?:Application saga|Saga aplicației) \\|.*")).toList();
        if (claims.size() != 1 || !claims.getFirst().matches("\\| (?:Application saga|Saga aplicației) \\| NOT RUN \\|.*"))
            throw new IllegalStateException("DOC-STRATEGY-EVIDENCE complete application remains NOT RUN");
    }
}
