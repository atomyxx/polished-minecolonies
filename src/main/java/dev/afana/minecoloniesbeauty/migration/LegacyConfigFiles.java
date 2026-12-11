package dev.afana.minecoloniesbeauty.migration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.FileAlreadyExistsException;

public final class LegacyConfigFiles {
    public static boolean importIfAbsent(Path directory, String side) throws IOException {
        if (!side.equals("client") && !side.equals("server")) throw new IllegalArgumentException("Invalid config side");
        Path oldFile = directory.resolve("minecoloniesbeauty-" + side + ".toml");
        Path newFile = directory.resolve("polishedminecolonies-" + side + ".toml");
        if (Files.exists(newFile) || !Files.isRegularFile(oldFile)) return false;
        Path temporary = Files.createTempFile(directory, ".polished-config-import-", ".tmp");
        try {
            Files.copy(oldFile, temporary, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(temporary, newFile);
            } catch (FileAlreadyExistsException race) {
                return false;
            }
            return true;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private LegacyConfigFiles() { }
}
