package atf.libraries.governance;

import atf.governance.LibraryIdentity;
import atf.governance.documentation.DocumentationGovernance;
import atf.governance.documentation.DocumentationProfile;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Native acceptance qualifies the loaded pair and actual shared calls, without copying producer tests. */
@AtfComponentTest
public class GovernanceLibraryAdoptionTest {
    @Test void selectedPairMatchesTheLoadedJarAndEmbeddedPom() throws Exception {
        Path root=Path.of("").toAbsolutePath();
        while(root!=null&&!Files.isRegularFile(root.resolve("lib/library-provenance.json"))) root=root.getParent();
        assertNotNull(root);
        var record=new ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile()).path("governanceLibrary");
        String coordinate=record.path("coordinate").asText();
        String version=coordinate.substring(coordinate.lastIndexOf(':')+1);
        Path jar=root.resolve("lib/atf-governance-kit-"+version+".jar");
        Path pom=root.resolve("lib/atf-governance-kit-"+version+".pom");
        var loaded=LibraryIdentity.loaded(DocumentationGovernance.class);
        assertTrue(loaded.archive());
        assertEquals(sha256(jar),loaded.sha256().toLowerCase(java.util.Locale.ROOT));
        assertEquals(record.path("jarSha256").asText().toLowerCase(java.util.Locale.ROOT),sha256(jar));
        assertEquals(record.path("pomSha256").asText().toLowerCase(java.util.Locale.ROOT),sha256(pom));
        try(var archive=new JarFile(jar.toFile())) {
            assertArrayEquals(Files.readAllBytes(pom),archive.getInputStream(archive.getJarEntry(
                    "META-INF/maven/atf.api/atf-governance-kit/pom.xml")).readAllBytes());
            assertTrue(archive.stream().noneMatch(entry->entry.getName().endsWith(".java")));
        }
    }

    @Test void actualLibraryRejectsAnInvalidDocumentAndAcceptsItsRepair(@TempDir Path root) throws Exception {
        Path file=root.resolve("README.md");
        String valid="# Fixture contract\n\n## At a glance\n\nThe caller owns acceptance.\n";
        Files.writeString(file,valid+"\n<div style='width:50%'>layout</div>\n");
        var profile=DocumentationProfile.defaults("en");
        var violations=DocumentationGovernance.validate(root,file,Files.readAllLines(file),profile,DocumentationGovernance.Rule.STYLE);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().allMatch(item->item.line()>0&&!item.code().isBlank()));
        Files.writeString(file,valid);
        assertEquals(List.of(),DocumentationGovernance.validate(root,file,Files.readAllLines(file),profile,DocumentationGovernance.Rule.STYLE));
    }

    private static String sha256(Path file) throws Exception {
        return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }
}
