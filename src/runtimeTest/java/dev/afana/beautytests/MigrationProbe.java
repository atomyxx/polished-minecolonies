package dev.afana.beautytests;

import com.mojang.authlib.GameProfile;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.registries.ForgeRegistries;
import java.nio.file.Files;
import java.util.UUID;

final class MigrationProbe {
    private static final BlockPos CHEST = new BlockPos(0, 128, 0);
    private static final UUID PLAYER = UUID.fromString("59321cd7-0bc6-4b79-bb4a-43276a1e5627");

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("migrationprobe").requires(s -> s.hasPermission(4))
            .then(Commands.literal("historyprepare").executes(c -> history(c.getSource(), true)))
            .then(Commands.literal("historyverify").executes(c -> history(c.getSource(), false)))
            .then(Commands.literal("prepare").executes(c -> run(c.getSource(), true)))
            .then(Commands.literal("verify").executes(c -> run(c.getSource(), false))));
    }

    private static int history(net.minecraft.commands.CommandSourceStack source, boolean prepare) {
        try {
            var store = dev.afana.minecoloniesbeauty.history.HistoryStore.get(source.getServer().overworld());
            if (prepare) {
                var method = store.getClass().getDeclaredMethod("journal", int.class, int.class);
                method.setAccessible(true);
                var journal = (dev.afana.minecoloniesbeauty.history.HistoryTimeline) method.invoke(store, 417, 91);
                journal.observe(725, new dev.afana.minecoloniesbeauty.history.HistoryTimeline.State("Builder", "1,2,3", "Residence", false, 3));
                journal.observe(730, new dev.afana.minecoloniesbeauty.history.HistoryTimeline.State("Chef", "1,2,3", "Residence", true, 4));
                ((net.minecraft.world.level.saveddata.SavedData) store).setDirty();
            } else {
                var journal = store.find(417, 91);
                check(journal != null && journal.started == 725, "history start");
                check(journal.state.job().equals("Chef") && journal.state.homeLevel() == 4 && journal.state.sick(), "history state");
                check(journal.entries.stream().anyMatch(e -> e.text().equals("Builder") && e.start() == 725), "old career entry");
            }
            source.sendSuccess(() -> Component.literal("PASS migration history " + (prepare ? "saved fixture" : "retained journal and state")), false);
            return 1;
        } catch (ReflectiveOperationException exception) { throw new IllegalStateException(exception); }
    }

    private static int run(net.minecraft.commands.CommandSourceStack source, boolean prepare) {
        try {
            var server = source.getServer();
            var world = server.overworld();
            world.setChunkForced(0, 0, true);
            var root = server.getWorldPath(LevelResource.ROOT);
            var file = root.resolve("playerdata").resolve(PLAYER + ".dat");
            if (prepare) {
                var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecoloniesbeauty", "colony_map_2"));
                check(item != null && item != net.minecraft.world.item.Items.AIR, "old map registry");
                var map = new ItemStack(item);
                map.getOrCreateTag().putInt("colony", 417);
                map.getOrCreateTag().putString("beauty_dimension", "minecraft:overworld");
                map.getOrCreateTag().putString("migration_sentinel", "unchanged");
                world.setBlockAndUpdate(CHEST, Blocks.CHEST.defaultBlockState());
                ((ChestBlockEntity) world.getBlockEntity(CHEST)).setItem(0, map.copy());
                var entity = new ItemEntity(world, 3.5, 130, 3.5, map.copy());
                entity.setUnlimitedLifetime();
                entity.setNoGravity(true);
                entity.addTag("migration_probe_map");
                check(world.addFreshEntity(entity), "spawn map");
                var player = new ServerPlayer(server, world, new GameProfile(PLAYER, "MigrationFixture"));
                player.getInventory().setItem(0, map.copy());
                Files.createDirectories(file.getParent());
                NbtIo.writeCompressed(player.saveWithoutId(new CompoundTag()), file.toFile());
                source.sendSuccess(() -> Component.literal("PASS migration fixture prepared: chest, dropped map, offline player inventory"), false);
            } else {
                check(ForgeRegistries.ITEMS.containsKey(new ResourceLocation("polishedminecolonies", "colony_map_2")), "new map registry");
                var chest = (ChestBlockEntity) world.getBlockEntity(CHEST);
                check(chest != null, "chest survives");
                verify(chest.getItem(0));
                var entities = world.getEntitiesOfClass(ItemEntity.class, new AABB(-16, 100, -16, 16, 150, 16),
                    e -> e.getTags().contains("migration_probe_map"));
                check(entities.size() == 1, "exactly one dropped map");
                verify(entities.get(0).getItem());
                var saved = NbtIo.readCompressed(file.toFile());
                var player = new ServerPlayer(server, world, new GameProfile(PLAYER, "MigrationFixture"));
                player.load(saved);
                verify(player.getInventory().getItem(0));
                check(player.getInventory().items.stream().filter(s -> !s.isEmpty()).count() == 1, "no duplicate player items");
                NbtIo.writeCompressed(player.saveWithoutId(new CompoundTag()), file.toFile());
                source.sendSuccess(() -> Component.literal("PASS migration maps: chest, dropped entity and offline player load; count=1 and binding/NBT intact"), false);
            }
            return 1;
        } catch (Exception failure) {
            com.mojang.logging.LogUtils.getLogger().error("Migration probe failed", failure);
            throw new IllegalStateException("Migration probe failed", failure);
        }
    }

    private static void verify(ItemStack map) {
        check(ForgeRegistries.ITEMS.getKey(map.getItem()).equals(new ResourceLocation("polishedminecolonies", "colony_map_2")), "migrated map item");
        check(map.getCount() == 1, "map count");
        var tag = map.getTag();
        check(tag != null && tag.getInt("colony") == 417, "colony binding");
        check(tag.getString("beauty_dimension").equals("minecraft:overworld"), "dimension binding");
        check(tag.getString("migration_sentinel").equals("unchanged"), "extra NBT");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
