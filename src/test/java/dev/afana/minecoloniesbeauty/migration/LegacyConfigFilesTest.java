package dev.afana.minecoloniesbeauty.migration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;

class LegacyConfigFilesTest {
    @TempDir Path directory;
    @Test void splitRecipeControlsPreservesDisabledPreferenceAndExplicitNewValue() throws Exception {
        var file=directory.resolve("polishedminecolonies-client.toml");
        Files.writeString(file,"[blocks]\nrecipeTeaching = false\ncitizenHistory = true\n");
        ConfigMigration.splitRecipeControls(file);
        try(var config=com.electronwill.nightconfig.core.file.CommentedFileConfig.of(file)) {
            config.load();assertEquals(false,config.get("blocks.recipeReorder"));assertEquals(true,config.get("blocks.citizenHistory"));
        }
        Files.writeString(file,"[blocks]\nrecipeTeaching = false\nrecipeReorder = true\n");
        String before=Files.readString(file);ConfigMigration.splitRecipeControls(file);assertEquals(before,Files.readString(file));
    }

    @Test void oldOnlyImportsExactlyAndRetainsOriginalAcrossRestarts() throws Exception {
        for (String side : new String[]{"client", "server"}) {
            Path old = directory.resolve("minecoloniesbeauty-" + side + ".toml");
            Path current = directory.resolve("polishedminecolonies-" + side + ".toml");
            byte[] contents = ("# User settings\n[blocks]\ncitizenHistory = false\n").getBytes(java.nio.charset.StandardCharsets.UTF_8);
            Files.write(old, contents);
            assertTrue(LegacyConfigFiles.importIfAbsent(directory, side));
            assertArrayEquals(contents, Files.readAllBytes(current));
            assertArrayEquals(contents, Files.readAllBytes(old));
            Files.writeString(current, "# New user's edits");
            assertFalse(LegacyConfigFiles.importIfAbsent(directory, side));
            assertEquals("# New user's edits", Files.readString(current));
        }
    }

    @Test void newAlwaysWinsWhenBothExist() throws Exception {
        Files.writeString(directory.resolve("minecoloniesbeauty-server.toml"), "old");
        Files.writeString(directory.resolve("polishedminecolonies-server.toml"), "new");
        assertFalse(LegacyConfigFiles.importIfAbsent(directory, "server"));
        assertEquals("new", Files.readString(directory.resolve("polishedminecolonies-server.toml")));
    }

    @Test void missingOldDoesNotCreateDefaultsOrDirectories() throws Exception {
        assertFalse(LegacyConfigFiles.importIfAbsent(directory.resolve("not-created"), "server"));
        assertFalse(Files.exists(directory.resolve("not-created")));
        Files.writeString(directory.resolve("polishedminecolonies-client.toml"), "new");
        assertFalse(LegacyConfigFiles.importIfAbsent(directory, "client"));
        assertEquals("new", Files.readString(directory.resolve("polishedminecolonies-client.toml")));
    }
}
