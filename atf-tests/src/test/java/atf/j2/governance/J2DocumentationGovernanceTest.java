package atf.j2.governance;

import atf.testkit.AtfComponentTest;
import atf.api.tests.governance.documentation.DocumentationGovernanceSupport;
import atf.governance.documentation.DocumentationGovernance;
import atf.governance.packages.PackageCohesionRules;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** J2 owns deployment facts and mandatory rule selection; the library owns Markdown algorithms. */
@AtfComponentTest
public class J2DocumentationGovernanceTest {
    @Test
    void activeReferencesRequireVerifiedLocalProvenance(@org.junit.jupiter.api.io.TempDir java.nio.file.Path proof) throws Exception {
        var root = J2Project.root();
        var receipt = proof.resolve("project-references.json");
        var process = new ProcessBuilder("node", root.resolve("config/atf-governance-tools/atf-governance-kit-1.0.0-g2-t5-tools-loader.mjs").toString(),
                "project-documents", root.toString(), "atf_j2", "crististefanita")
                .directory(root.toFile()).redirectErrorStream(true).redirectOutput(receipt.toFile()).start();
        try {
            if (!process.waitFor(60, java.util.concurrent.TimeUnit.SECONDS)) {
                throw new AssertionError("Project reference governance timed out");
            }
            if (process.exitValue() != 0) {
                throw new AssertionError(Files.readString(receipt));
            }
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }

    @Test void allCurrentDocumentsExecuteTheRequiredSharedRules() throws Exception {
        Path root=J2Project.root();
        var findings=new ArrayList<DocumentationGovernanceSupport.Violation>();
        int documents=0;
        try(var files=Files.walk(root)) {
            for(Path file:files.filter(path->DocumentationGovernanceSupport.isGovernedMarkdown(root,path)).toList()) {
                documents++;
                DocumentationGovernanceSupport.validateShared(file,root,findings,
                        DocumentationGovernanceSupport.visualProfile(),DocumentationGovernance.Rule.PATHS,
                        DocumentationGovernance.Rule.ARTIFACT_NAMES,DocumentationGovernance.Rule.LINKS);
            }
        }
        assertTrue(documents>=40,"A missing inventory must not pass");
        DocumentationGovernanceSupport.assertNoViolations("J2 required shared rules",findings);
    }

    @Test void configurationAndProvenanceHaveOneAuthoritativeLocation() throws Exception {
        requireLayout(J2Project.root());
    }

    @Test void missingMovesAndDuplicateRootCopiesAreRejected(@TempDir Path root) throws Exception {
        var paths=List.of("config/atf.yaml","lib/library-provenance.json","config/provenance/platform-provenance.json",
                "docs/execution/ATF_Workspace_Rules.md");
        for(String name:paths) {Path file=root.resolve(name);Files.createDirectories(file.getParent());Files.writeString(file,"fixture");}
        requireLayout(root);
        for(String name:paths) {
            Path file=root.resolve(name);Files.delete(file);
            assertThrows(IllegalStateException.class,()->requireLayout(root),name);
            Files.writeString(file,"fixture");requireLayout(root);
        }
        for(String name:List.of("AGENTS.md","atf.yaml","library-provenance.json","platform-provenance.json")) {
            Files.writeString(root.resolve(name),"duplicate");
            assertThrows(IllegalStateException.class,()->requireLayout(root),name);
            Files.delete(root.resolve(name));requireLayout(root);
        }
    }

    @Test void documentsTheActualModulesAndSelectedLibraryVersions() throws Exception {
        Path root=J2Project.root();
        String architecture=Files.readString(root.resolve("docs/architecture/ATF_Architecture.md"));
        int count = J2Project.MODULES.size();
        assertTrue(architecture.contains("The reactor declares exactly "+count+" local modules.")
                || architecture.contains("Reactorul declară exact "+count+" module locale."));
        String readme=Files.readString(root.resolve("README.md"));
        for(String module:J2Project.MODULES) assertTrue(readme.contains("("+module+"/README.md)"),module);
        String guide=Files.readString(root.resolve("lib/README.md"));
        assertDocumentedVersions(root,guide);
        var version=J2Project.pom(root).getElementsByTagName("atf.core.version").item(0).getTextContent();
        String mutant=guide.replace("atf-core:"+version,"atf-core:0.0.0-obsolete");
        assertNotEquals(guide,mutant);
        assertThrows(IllegalStateException.class,()->assertDocumentedVersions(root,mutant));
        assertDocumentedVersions(root,guide+"\nHistorical example: atf-core:0.0.0-obsolete\n");
    }

    @Test void moduleDiscoveryRetainsTheReportDirectoryAndPreviewSettings() throws Exception {
        Path root=J2Project.root();
        Path yaml=root.resolve("config/atf.yaml");
        for(Path start:java.util.stream.Stream.concat(java.util.stream.Stream.of(root),
                J2Project.MODULES.stream().map(root::resolve)).toList()) {
            assertEquals(yaml,atf.core.config.module.AtfModuleConfigurationLoader.discover(start));
            assertEquals(yaml,atf.core.config.source.ApiBootstrapConfigurationLoader.discover(start));
            var settings=atf.reporting.configuration.AtfReportConfigurationLoader.load(
                    new atf.reporting.configuration.AtfReportConfigurationContext(start,null,null));
            assertEquals(root.resolve("artifacts/reports"),settings.outputDirectory());
            assertEquals(240,settings.reportingSettings().assertionMaxDisplayCharacters());
            assertEquals(12000,settings.reportingSettings().bodyMaxDisplayCharacters());
        }
    }

    @Test void thematicNavigationKeepsIndexedGroupsOfAtMostEightEntries() throws Exception {
        Path root = J2Project.root();
        requireNavigation(root, root.resolve("docs"));
        for (String module : J2Project.MODULES) {
            Path docs = root.resolve(module).resolve("docs");
            if (Files.isDirectory(docs)) requireNavigation(root, docs);
        }
    }

    @Test void oversizedAndUnindexedGroupsHaveIndependentRepairs(@TempDir Path root) throws Exception {
        Path docs=Files.createDirectory(root.resolve("docs"));
        Files.writeString(docs.resolve("README.md"),"# Index");
        for(int index=0;index<7;index++) Files.writeString(docs.resolve("Guide"+index+".md"),"# Guide");
        Path artifacts = Files.createDirectory(docs.resolve("artifacts"));
        Files.writeString(artifacts.resolve("README.md"), "# Generated");
        requireNavigation(root, docs);
        Files.writeString(docs.resolve("Guide7.md"),"# Extra");
        var overBudget = assertThrows(IllegalStateException.class, () -> requireNavigation(root, docs));
        assertTrue(overBudget.getMessage().contains("UNREVIEWED, scope=docs"));
        Files.delete(docs.resolve("Guide7.md"));requireNavigation(root, docs);
        Path group = Files.createDirectory(docs.resolve("topic"));
        Path guide = Files.writeString(group.resolve("README.md"), "# Topic");
        var extraGroup = assertThrows(IllegalStateException.class, () -> requireNavigation(root, docs));
        assertTrue(extraGroup.getMessage().contains("UNREVIEWED, scope=docs"));
        Files.delete(guide);
        Files.delete(group);
        requireNavigation(root, docs);
        Files.delete(docs.resolve("README.md"));
        var missing = assertThrows(IllegalStateException.class, () -> requireNavigation(root, docs));
        assertTrue(missing.getMessage().contains("missing README indexes=[docs]"));
        Files.writeString(docs.resolve("README.md"),"# Index");requireNavigation(root, docs);
    }

    private static void requireNavigation(Path root, Path docs) throws Exception {
        Map<String, Set<String>> groups = new TreeMap<>();
        Path scope = root.relativize(docs);
        try (var tree = Files.walk(docs)) {
            for (Path file : tree.filter(path -> !Files.isSymbolicLink(path))
                    .filter(path -> DocumentationGovernanceSupport.isGovernedMarkdown(root, path)).toList()) {
                Path current = root.relativize(file);
                while (!current.equals(scope)) {
                    Path parent = current.getParent();
                    String key = parent.toString().replace('\\', '/');
                    groups.computeIfAbsent(key, ignored -> new TreeSet<>()).add(current.getFileName().toString());
                    current = parent;
                }
            }
        }
        if (groups.isEmpty()) throw new IllegalStateException("DOC-NAVIGATION: no governed guides in " + scope);
        var missingIndexes = groups.entrySet().stream().filter(entry -> !entry.getValue().contains("README.md"))
                .map(Map.Entry::getKey).toList();
        var overBudget = PackageCohesionRules.check(groups, 8, Map.of());
        if (!overBudget.isEmpty() || !missingIndexes.isEmpty()) {
            throw new IllegalStateException("DOC-NAVIGATION groups over budget=" + overBudget
                    + "; missing README indexes=" + missingIndexes);
        }
    }

    private static void assertDocumentedVersions(Path root,String guide) throws Exception {
        var pom=J2Project.pom(root);
        for(String artifact:List.of("core","reporting","console","mock","test-kit","governance-kit")) {
            String key=artifact.equals("test-kit")?"testkit":artifact.equals("governance-kit")?"governancekit":artifact;
            String version=pom.getElementsByTagName("atf."+key+".version").item(0).getTextContent();
            String prefix="| atf-"+artifact+":";
            var rows=guide.lines().filter(line->line.startsWith(prefix)).toList();
            if(rows.size()!=1||!rows.getFirst().startsWith(prefix+version+" |"))
                throw new IllegalStateException("DOC-LIBRARY-VERSION "+artifact+" selected="+version);
        }
    }

    private static void requireLayout(Path root) {
        for(String name:List.of("config/atf.yaml","lib/library-provenance.json","config/provenance/platform-provenance.json",
                "docs/execution/ATF_Workspace_Rules.md"))
            if(!Files.isRegularFile(root.resolve(name))) throw new IllegalStateException("J2-LAYOUT-MISSING "+name);
        for(String name:List.of("AGENTS.md","atf.yaml","library-provenance.json","platform-provenance.json"))
            if(Files.exists(root.resolve(name))) throw new IllegalStateException("J2-LAYOUT-DUPLICATE "+name);
    }
}
