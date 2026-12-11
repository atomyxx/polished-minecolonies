package dev.afana.minecoloniesbeauty.migration;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.loading.FMLConfig;
import net.minecraftforge.fml.loading.FMLPaths;
import java.nio.file.Path;
import java.io.IOException;
import java.io.UncheckedIOException;

public final class ConfigMigration {
    public static void beforeRegistration() {
        migrate(FMLPaths.CONFIGDIR.get(), "client");
        try { splitRecipeControls(FMLPaths.CONFIGDIR.get().resolve("polishedminecolonies-client.toml")); }
        catch(IOException e) { throw new UncheckedIOException("Cannot preserve recipe control preferences",e); }
        migrate(FMLPaths.GAMEDIR.get().resolve(FMLConfig.getConfigValue(FMLConfig.ConfigValue.DEFAULT_CONFIG_PATH)), "server");
    }

    public static void splitRecipeControls(Path file) throws IOException {
        if(!java.nio.file.Files.isRegularFile(file))return;
        Boolean enabled;
        try(var config=com.electronwill.nightconfig.core.file.CommentedFileConfig.builder(file).sync().build()) {
            config.load();
            if(config.contains("blocks.recipeReorder"))return;
            Object previous=config.get("blocks.recipeTeaching");
            if(!(previous instanceof Boolean))return;
            enabled=(Boolean)previous;
        }
        Path temporary=java.nio.file.Files.createTempFile(file.getParent(),".recipe-controls-",".toml");
        try {
            java.nio.file.Files.copy(file,temporary,java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            try(var config=com.electronwill.nightconfig.core.file.CommentedFileConfig.builder(temporary).sync().build()) {
                config.load();config.set("blocks.recipeReorder",enabled);config.save();
            }
            java.nio.file.Files.move(temporary,file,java.nio.file.StandardCopyOption.ATOMIC_MOVE,java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } finally {
            java.nio.file.Files.deleteIfExists(temporary);
        }
    }

    public static void migrate(Path directory, String side) {
        try {
            if (LegacyConfigFiles.importIfAbsent(directory, side)) {
                LogUtils.getLogger().info("Imported legacy {} config into Polished MineColonies; original file retained", side);
            } else if (java.nio.file.Files.exists(directory.resolve("minecoloniesbeauty-" + side + ".toml"))
                && java.nio.file.Files.exists(directory.resolve("polishedminecolonies-" + side + ".toml"))) {
                LogUtils.getLogger().info("Using existing Polished MineColonies {} config; legacy file left unchanged", side);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Cannot import legacy configuration; refusing to replace it with defaults", exception);
        }
    }

    private ConfigMigration() { }
}
