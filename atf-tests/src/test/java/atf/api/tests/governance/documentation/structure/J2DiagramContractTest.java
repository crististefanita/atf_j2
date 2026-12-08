package atf.api.tests.governance.documentation.structure;

import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import atf.governance.maven.MavenProject;
import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.*;

/** Local diagram claims are compared with executable dependency facts; parsing belongs to Governance Kit. */
@AtfComponentTest
public class J2DiagramContractTest {
    private static final String ARCHITECTURE = "docs/architecture/ATF_Architecture.md";
    private static final String REVIEW = "docs/governance/ATF_Evidence_Review.md";
    private static final Map<String, String> ARTIFACTS = Map.of(
            "Core", "atf-core", "Mock", "atf-mock", "Reporting", "atf-reporting",
            "SQL", "atf-sql", "Validation", "atf-validation", "Kit", "atf-test-kit");

    @Test void dependencyArrowsMatchEveryDirectAtfScope() throws Exception {
        Path root = locateProjectRoot();
        requireDependencies(Files.readString(root.resolve(ARCHITECTURE)), eventuatePom(root));
    }

    @Test void changedArrowsAndChangedPomScopesAreIndependentlyRejected() throws Exception {
        Path root = locateProjectRoot();
        String source = Files.readString(root.resolve(ARCHITECTURE));
        String pom = eventuatePom(root);
        String wrongArrow = source.replaceFirst("Eventuate -->\\|([^|]+)\\| SQL", "Eventuate -.->|$1| SQL");
        assertNotEquals(source, wrongArrow);
        assertThrows(IllegalStateException.class, () -> requireDependencies(wrongArrow, pom));
        String kit = "<artifactId>atf-test-kit</artifactId><version>${atf.testkit.version}</version><scope>test</scope>";
        String wrongPom = pom.replace(kit, kit.replace("<scope>test</scope>", "<scope>compile</scope>"));
        assertNotEquals(pom, wrongPom);
        assertThrows(IllegalStateException.class, () -> requireDependencies(source, wrongPom));
        String reversed = source.replaceFirst("(Eventuate\\[[^\\n]+?\\]) -->\\|([^|]+)\\| (Core\\[[^\\n]+?\\])",
                "$3 -->|$2| $1");
        assertNotEquals(source, reversed);
        assertThrows(IllegalStateException.class, () -> requireDependencies(reversed, pom));
        requireDependencies(source, pom);
    }

    @Test void observedFactsCannotSupplyTheirOwnExpectation() throws Exception {
        String source = Files.readString(locateProjectRoot().resolve("README.md"));
        requireIndependentInputs(source);
        String mutant = source.replace("Expected[", "Facts[").replaceAll("(\\b)Expected(?=\\s)", "$1Facts");
        assertNotEquals(source, mutant);
        assertThrows(IllegalStateException.class, () -> requireIndependentInputs(mutant));
        requireIndependentInputs(source);
    }

    @Test void convergenceLoopCannotReturnToTheMutationNode() throws Exception {
        Path root = locateProjectRoot();
        String source = Files.readString(root.resolve("atf-test-eventuate/src/main/java/atf/eventuate/live/README.md"));
        requireNoMutationReplay(source);
        String mutant = source.replaceFirst("Read -->\\|([^|]+)\\| Read", "Read -->|$1| Post");
        assertNotEquals(source, mutant);
        assertThrows(IllegalStateException.class, () -> requireNoMutationReplay(mutant));
        requireNoMutationReplay(source);
    }

    @Test void localReviewCannotClaimApplicationPassOrAutomaticPublication() throws Exception {
        String source = Files.readString(locateProjectRoot().resolve(REVIEW));
        requireLocalReview(source);
        String mutant = source.replace("| LOCAL PILOT |", "| PASS |");
        assertNotEquals(source, mutant);
        assertThrows(IllegalStateException.class, () -> requireLocalReview(mutant));
        String automatic = source.replace("Human[", "Publish[");
        assertNotEquals(source, automatic);
        assertThrows(IllegalStateException.class, () -> requireLocalReview(automatic));
        requireLocalReview(source);
    }

    private static void requireDependencies(String source, String pom) throws Exception {
        var graph = graph(source, "Eventuate");
        var actual = MavenProject.parse(pom).dependencies(MavenProject.DependencyRegion.DIRECT).stream()
                .filter(row -> row.groupId().equals("atf.api"))
                .collect(Collectors.toMap(MavenProject.Dependency::artifactId, row -> row.scope().isBlank() ? "compile" : row.scope()));
        require(actual.keySet().equals(Set.copyOf(ARTIFACTS.values())), "DOC-DIAGRAM-DEPENDENCY-INVENTORY");
        require(graph.edges().size() == actual.size(), "DOC-DIAGRAM-DEPENDENCY-POPULATION");
        for (var edge : graph.edges()) {
            String artifact = ARTIFACTS.get(edge.to());
            require(edge.from().equals("Eventuate") && artifact != null, "DOC-DIAGRAM-DEPENDENCY-DIRECTION");
            String expected = actual.get(artifact).equals("test") ? "-.->" : "-->";
            require(edge.kind().equals(expected), "DOC-DIAGRAM-DEPENDENCY-SCOPE " + artifact);
        }
        require(graph.edges().stream().map(MermaidGraph.Edge::to).collect(Collectors.toSet()).equals(ARTIFACTS.keySet()),
                "DOC-DIAGRAM-DEPENDENCY-COVERAGE");
    }

    private static void requireIndependentInputs(String source) {
        var graph = graph(source, "Audit");
        require(edge(graph, "Expected", "Audit") && edge(graph, "Facts", "Audit"), "DOC-DIAGRAM-INDEPENDENT-INPUTS");
        require(!edge(graph, "Facts", "Expected"), "DOC-DIAGRAM-SELF-EXPECTATION");
    }

    private static void requireNoMutationReplay(String source) {
        var graph = graph(source, "Post");
        require(edge(graph, "Prepare", "Post") && edge(graph, "Post", "Read") && edge(graph, "Read", "Read"),
                "DOC-DIAGRAM-READ-CONVERGENCE");
        require(graph.edges().stream().noneMatch(row -> row.to().equals("Post") && !row.from().equals("Prepare")),
                "DOC-DIAGRAM-MUTATION-REPLAY");
    }

    private static void requireLocalReview(String source) {
        String runtime = "\\| (?:J2 LangGraph runtime|Execuția LangGraph în J2) \\|";
        var rows = MarkdownSource.parse(source).visibleLines().stream().filter(line -> line.matches(runtime + ".*")).toList();
        require(rows.size() == 1 && rows.getFirst().matches(runtime + " LOCAL PILOT \\|"), "DOC-DIAGRAM-REVIEW-STATUS");
        var graph = graph(source, "State");
        require(edge(graph, "State", "Verify") && edge(graph, "State", "Refuse") && edge(graph, "Verify", "Refuse"),
                "DOC-DIAGRAM-REVIEW-REFUSAL");
        require(edge(graph, "Verify", "Human") && !graph.nodes().contains("Publish"), "DOC-DIAGRAM-HUMAN-REVIEW");
    }

    private static MermaidGraph graph(String source, String node) {
        var graphs = MarkdownSource.parse(source).blocks().stream().filter(block -> block.language().equals("mermaid"))
                .map(block -> MermaidGraph.parse(block.body())).filter(graph -> graph.nodes().contains(node)).toList();
        require(graphs.size() == 1, "DOC-DIAGRAM-REQUIRED " + node);
        return graphs.getFirst();
    }

    private static boolean edge(MermaidGraph graph, String from, String to) {
        return graph.edges().stream().anyMatch(row -> row.from().equals(from) && row.to().equals(to));
    }

    private static void require(boolean valid, String code) { if (!valid) throw new IllegalStateException(code); }
    private static String eventuatePom(Path root) throws Exception { return Files.readString(root.resolve("atf-test-eventuate/pom.xml")); }
}
