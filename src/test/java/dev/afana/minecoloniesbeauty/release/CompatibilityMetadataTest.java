package dev.afana.minecoloniesbeauty.release;

import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;
import org.junit.jupiter.api.Test;
import java.util.zip.ZipFile;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

class CompatibilityMetadataTest {
    private String metadata(String property) throws Exception {
        try (var jar = new ZipFile(System.getProperty(property))) {
            return new String(jar.getInputStream(jar.getEntry("META-INF/neoforge.mods.toml")).readAllBytes(), StandardCharsets.UTF_8);
        }
    }
    private String dependency(String metadata, String owner, String id) {
        for (String block : metadata.split(Pattern.quote("[[dependencies." + owner + "]]"))) {
            if (Pattern.compile("modId\\s*=\\s*\"" + Pattern.quote(id) + "\"").matcher(block).find()) {
                var match = Pattern.compile("versionRange\\s*=\\s*\"([^\"]+)\"").matcher(block);
                if (match.find()) return match.group(1);
            }
        }
        throw new AssertionError("Missing dependency " + id);
    }
    private boolean accepts(String range, String version) throws Exception {
        return VersionRange.createFromVersionSpec(range).containsVersion(new DefaultArtifactVersion(version));
    }
    @Test void advertisedMineColoniesRangeHasTestedEndpointsAndExcludesFutureBuilds() throws Exception {
        String range = dependency(metadata("addonJar"), "polishedminecolonies", "minecolonies");
        assertTrue(accepts(range, "1.1.1420-1.21.1"));
        assertTrue(accepts(range, "1.1.1448-1.21.1"));
        assertTrue(accepts(range, "1.1.1449-1.21.1-snapshot"));
        assertFalse(accepts(range, "1.1.1419-1.21.1"));
        assertTrue(accepts(range, "1.1.1457-1.21.1-snapshot"));
        assertFalse(accepts(range, "1.1.1458-1.21.1-snapshot"));
    }
    @Test void upstreamMetadataRejectsMinecraft120DespiteWebsiteTags() throws Exception {
        for (String[] mod : new String[][]{{"minecoloniesJar", "minecolonies"}, {"structurizeJar", "structurize"}}) {
            String range = dependency(metadata(mod[0]), mod[1], "minecraft");
            assertTrue(accepts(range, "1.21.1"));
            assertFalse(accepts(range, "1.20"));
        }
        assertTrue(accepts(dependency(metadata("minecoloniesJar"), "minecolonies", "structurize"), "1.0.840-1.21.1"));
    }
}
