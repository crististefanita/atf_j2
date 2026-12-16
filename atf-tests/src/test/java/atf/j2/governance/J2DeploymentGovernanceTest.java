package atf.j2.governance;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.Locale;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;
@AtfComponentTest
public class J2DeploymentGovernanceTest {
    @TempDir Path fixture;
    @Test void requiresDeclaredModulesAndSourceFreeReporting() throws Exception { J2Project.requireDeployment(J2Project.root()); }
    @Test void rejectsMissingDuplicateAndForeignModules() throws Exception {
        for (String value : java.util.List.of("missing", "duplicate", "foreign")) {
            seed();
            Path pom = fixture.resolve("pom.xml");
            String xml = Files.readString(pom);
            xml = switch (value) {
                case "missing" -> xml.replace("<module>atf-validation</module>", "");
                case "duplicate" -> xml.replace("<module>atf-validation</module>", "<module>atf-validation</module><module>atf-validation</module>");
                default -> xml.replace("<module>atf-validation</module>", "<module>unknown</module>");
            };
            Files.writeString(pom, xml);
            assertThrows(IllegalStateException.class, () -> J2Project.requireDeployment(fixture), value);
        }
    }
    @Test void rejectsUndeclaredReportingSourceAndMissingPom() throws Exception {
        seed(); Files.createDirectories(fixture.resolve("atf-reporting"));
        assertThrows(IllegalStateException.class, () -> J2Project.requireDeployment(fixture));
        Files.delete(fixture.resolve("atf-reporting")); Files.delete(fixture.resolve("atf-validation/pom.xml"));
        assertThrows(IllegalStateException.class, () -> J2Project.requireDeployment(fixture));
    }
    @Test void rejectsUiSourceDirectoriesEvenWithoutAPom() throws Exception {
        seed();
        for (String module : java.util.List.of("atf-ui", "atf-debug-ui")) {
            Files.createDirectory(fixture.resolve(module));
            assertThrows(IllegalStateException.class, () -> J2Project.requireDeployment(fixture));
            Files.delete(fixture.resolve(module));
        }
    }
    @Test void rejectsUiDependenciesOutsideTheDeclaredReactor() throws Exception {
        seed();
        for (String artifact : java.util.List.of("atf-ui", "atf-debug-ui", "playwright")) {
            Files.writeString(fixture.resolve("atf-validation/pom.xml"), "<project><dependencies><dependency><artifactId>"
                    + artifact + "</artifactId></dependency></dependencies></project>");
            assertThrows(IllegalStateException.class, () -> J2Project.requireDeployment(fixture));
        }
    }
    @Test void bindsReportingCoordinatePomAndLoadedBinary() throws Exception {
        Path root = J2Project.root();
        var provenance = new ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile());
        String version = J2Project.pom(root).getElementsByTagName("atf.reporting.version").item(0).getTextContent();
        assertEquals("atf.api:atf-reporting:" + version, provenance.path("coordinate").asText());
        Path jar = root.resolve("lib/atf-reporting-" + version + ".jar");
        Path pom = root.resolve("lib/atf-reporting-" + version + ".pom");
        assertEquals(provenance.path("binarySha256").asText().toUpperCase(Locale.ROOT), J2Project.sha256(jar));
        assertEquals(provenance.path("publishedPomSha256").asText().toUpperCase(Locale.ROOT), J2Project.sha256(pom));
        Path loaded = Path.of(atf.reporting.configuration.ReportingSettings.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        assertTrue(Files.isRegularFile(loaded)); assertEquals(J2Project.sha256(jar), J2Project.sha256(loaded));
        try (var archive = new ZipFile(jar.toFile())) {
            assertArrayEquals(Files.readAllBytes(pom), archive.getInputStream(archive.getEntry("META-INF/maven/atf.api/atf-reporting/pom.xml")).readAllBytes());
            assertTrue(archive.stream().noneMatch(entry -> entry.getName().endsWith(".java")));
        }
    }
    @Test void retainsTheImportedPlatformSnapshotAsIdentifiedHistory() throws Exception {
        Path root=J2Project.root();
        var metadata=new ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile());
        var record=metadata.path("sourceImportHistory").get(0);
        Path file=root.resolve(record.path("file").asText()).normalize();
        assertTrue(file.startsWith(root.resolve("config/provenance")));
        assertEquals(record.path("sha256").asText().toUpperCase(java.util.Locale.ROOT),J2Project.sha256(file));
        var original=new ObjectMapper().readTree(file.toFile());
        assertTrue(original.path("files").size()>100);
        assertTrue(original.path("baseCommit").asText().matches("[a-f0-9]{40}"));
        assertTrue(record.path("role").asText().contains("historical"));
        assertFalse(Files.exists(root.resolve("platform-provenance.json")));
        var controls = metadata.path("historicalTestControls");
        Path archive = root.resolve(controls.path("file").asText()).normalize();
        assertTrue(archive.startsWith(root.resolve("config/provenance")));
        assertEquals(controls.path("sha256").asText().toUpperCase(java.util.Locale.ROOT), J2Project.sha256(archive));
    }
    private void seed() throws Exception {
        Files.writeString(fixture.resolve("pom.xml"), "<project><modules>" + J2Project.MODULES.stream().map(name -> "<module>" + name + "</module>").collect(java.util.stream.Collectors.joining()) + "</modules></project>");
        for (String module : J2Project.MODULES) { Path p = fixture.resolve(module); Files.createDirectories(p); Files.writeString(p.resolve("pom.xml"), "<project/>"); }
    }
}
