package atf.j2.governance;
import atf.api.tests.governance.layers.AtfJavaSourceInventory;
import atf.core.files.AtfJavaSourceReferences;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.packages.PackageCohesionRules;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import static org.junit.jupiter.api.Assertions.*;
@AtfComponentTest
public class J2OwnershipGovernanceTest {
    @Test void keepsJunitOutOfConsumerMainAndBusinessOutOfPlatform() throws Exception {
        Path root = J2Project.root();
        for (String module : J2Project.MODULES) {
            Path source = root.resolve(module + "/src/main");
            if (!Files.isDirectory(source)) continue;
            try (var files = Files.walk(source)) {
                for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                    String text = Files.readString(file);
                    for (String foreign : List.of("atf.shop", "atf.autoex")) assertFalse(AtfJavaSourceReferences.containsNamespace(text, foreign), file.toString());
                    if (module.equals("atf-test-eventuate")) for (String forbidden : List.of("org.junit", "atf.testkit"))
                        assertFalse(AtfJavaSourceReferences.containsNamespace(text, forbidden), file.toString());
                    else assertFalse(AtfJavaSourceReferences.containsNamespace(text, "atf.eventuate"), file.toString());
                }
            }
        }
        assertFalse(Files.isDirectory(root.resolve("atf-tests/src/main")), "Governance owns tests only");
    }
    @Test void detectsRealQualifiedReferencesAndIgnoresExamples() {
        assertTrue(AtfJavaSourceReferences.containsNamespace("class Bad { org.junit.jupiter.api.Test test; }", "org.junit"));
        assertFalse(AtfJavaSourceReferences.containsNamespace("// org.junit example\nclass Good { String name = \"org.junit\"; }", "org.junit"));
    }
    @Test void headlessSourcesCannotReferenceBrowserModules() throws Exception {
        for (String module : J2Project.MODULES) {
            Path source = J2Project.root().resolve(module + "/src");
            if (!Files.isDirectory(source)) continue;
            try (var files = Files.walk(source)) {
                for (Path file : files.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".java")).toList()) {
                    String code = Files.readString(file);
                    for (String namespace : List.of("atf.ui", "atf.debugui", "com.microsoft.playwright"))
                        assertFalse(AtfJavaSourceReferences.containsNamespace(code, namespace), file + " references " + namespace);
                }
            }
        }
    }
    @Test void keepsNewPackagesCohesiveAndNonempty() throws Exception {
        Path root = J2Project.root();
        J2Project.requireDeployment(root);
        var production = AtfJavaSourceInventory.mainSources(root);
        var tests = AtfJavaSourceInventory.testSources(root);
        assertFalse(production.isEmpty(), "J2 must contain governed production sources");
        assertFalse(tests.isEmpty(), "J2 must contain governed test sources");

        Map<Path, String> sourceSets = new TreeMap<>();
        production.forEach(file -> sourceSets.put(file, "main"));
        tests.forEach(file -> sourceSets.put(file, "test"));
        Map<String, List<String>> packages = new TreeMap<>();
        try (var context = JavaSourceContext.analyze(root, List.copyOf(sourceSets.keySet()))) {
            for (var source : context.sources()) {
                Path relative = source.relativePath();
                String packageName = source.facts().packageName();
                assertFalse(packageName.isBlank(), () -> "GOV-COHESION: declare the package of " + relative);
                String key = relative.getName(0) + ":" + sourceSets.get(root.resolve(relative)) + ":" + packageName;
                packages.computeIfAbsent(key, ignored -> new ArrayList<>()).add(relative.toString().replace('\\', '/'));
            }
        }
        var findings = PackageCohesionRules.check(packages, 8, Map.of());
        assertTrue(findings.isEmpty(), () -> "GOV-COHESION: split the named J2 packages by ownership: " + findings);
    }
}
