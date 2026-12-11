package dev.afana.beautytests;

import com.minecolonies.api.colony.requestsystem.requestable.StackList;
import dev.afana.minecoloniesbeauty.ServerConfig;
import dev.afana.minecoloniesbeauty.composter.SafeStockRequest;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.List;

@Mod("beautytests")
public final class RuntimeProbes {
    public RuntimeProbes() { MinecraftForge.EVENT_BUS.addListener(this::commands); }
    private void commands(RegisterCommandsEvent event) {
        MigrationProbe.register(event);
        event.getDispatcher().register(Commands.literal("beautytest").requires(s -> s.hasPermission(4))
            .then(Commands.literal("mapconversion").executes(c -> MapConversionProbe.run(c.getSource())))
            .then(Commands.literal("maprecipe").executes(c -> MapConversionProbe.recipe(c.getSource())))
            .then(Commands.literal("services").executes(c -> {
                boolean recipes = ServerConfig.RECIPE_REORDER.get(), students = ServerConfig.STUDENT_PROGRESS.get();
                try {
                    var type = dev.afana.minecoloniesbeauty.ServiceCapabilities.class;
                    var current = type.getDeclaredMethod("current"); current.setAccessible(true);
                    var broadcast = type.getDeclaredField("lastBroadcast"); broadcast.setAccessible(true);
                    for (boolean r : new boolean[]{false, true}) for (boolean s : new boolean[]{false, true}) {
                        ServerConfig.RECIPE_REORDER.set(r); ServerConfig.STUDENT_PROGRESS.set(s);
                        var snapshot = (dev.afana.minecoloniesbeauty.ServiceCapabilities.Snapshot) current.invoke(null);
                        check(snapshot.recipeReorder() == r && snapshot.studentProgress() == s, "independent service advertisement");
                        check(dev.afana.minecoloniesbeauty.ServiceCapabilities.CHANNEL.toVanillaPacket(snapshot,
                            net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT) != null, "registered snapshot encoder");
                        for (int i = 0; i < 20; i++) dev.afana.minecoloniesbeauty.ServiceCapabilities.tick(
                            new net.minecraftforge.event.TickEvent.ServerTickEvent(net.minecraftforge.event.TickEvent.Phase.END, () -> true, c.getSource().getServer()));
                        check(snapshot.equals(broadcast.get(null)), "server tick publishes changed service flags");
                    }
                    c.getSource().sendSuccess(() -> Component.literal("PASS services: four independent flag combinations, registered encoder, server tick publication"), false);
                    return 1;
                } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
                finally { ServerConfig.RECIPE_REORDER.set(recipes); ServerConfig.STUDENT_PROGRESS.set(students); }
            }))
            .then(Commands.literal("graphs").executes(c -> {
                try {
                    var ctor = com.minecolonies.core.colony.Colony.class.getDeclaredConstructor(int.class,
                        net.minecraft.world.level.Level.class, net.minecraft.core.BlockPos.class);
                    ctor.setAccessible(true);
                    // Unregistered fixture: no settlement, blocks, NPCs or user inventories are changed.
                    var colony = ctor.newInstance(987654, c.getSource().getLevel(), new net.minecraft.core.BlockPos(0, 80, 0));
                    var building = new com.minecolonies.core.colony.buildings.workerbuildings.BuildingCrusher(colony,
                        new net.minecraft.core.BlockPos(0, 80, 0));
                    var manager = colony.getRequestManager();
                    var roots = new java.util.ArrayList<com.minecolonies.api.colony.requestsystem.token.IToken<?>>();
                    for (String description : new String[]{dev.afana.minecoloniesbeauty.crusher.CrusherRequests.DESCRIPTION,
                        dev.afana.minecoloniesbeauty.crusher.CrusherRequests.DESCRIPTION,
                        dev.afana.minecoloniesbeauty.crusher.CrusherRequests.DESCRIPTION,
                        "com.minecolonies.coremod.request.compostable", "com.minecolonies.coremod.request.stacklist"}) {
                        roots.add(manager.createRequest(building.getRequester(), new StackList(List.of(new ItemStack(Items.STONE)), description, 16, 1, 64)));
                    }
                    building.getOpenRequestsByRequestableType().put(com.google.common.reflect.TypeToken.of(StackList.class), roots);
                    var child = manager.createRequest(building.getRequester(), new StackList(List.of(new ItemStack(Items.STONE)), "linked child", 16));
                    manager.getRequestForToken(roots.get(1)).addChild(child);
                    manager.getRequestForToken(child).setParent(roots.get(1));
                    manager.getRequestForToken(roots.get(2)).addDelivery(new ItemStack(Items.STONE, 16));
                    var original = List.copyOf(roots);
                    dev.afana.minecoloniesbeauty.crusher.CrusherRequests.cancel(building);
                    boolean removed = false;
                    try { removed = manager.getRequestForToken(original.get(0)) == null; } catch (IllegalArgumentException expected) { removed = true; }
                    check(removed, "unlinked addon root retired without worker AI");
                    for (int i = 1; i < original.size(); i++) check(manager.getRequestForToken(original.get(i)) != null, "protected root " + i);
                    check(manager.getRequestForToken(child).getParent().equals(original.get(1)), "child retained");
                    check(manager.getRequestForToken(original.get(2)).getDeliveries().get(0).getCount() == 16, "delivery record retained");
                    c.getSource().sendSuccess(() -> Component.literal("PASS native request manager: eligible root removed; linked, delivered, composter and native roots preserved; no assigned workers"), false);
                    return 1;
                } catch (Exception failure) {
                    com.mojang.logging.LogUtils.getLogger().error("Graph fixture failed", failure);
                    throw new IllegalStateException("Graph fixture failed", failure);
                }
            }))
            .then(Commands.literal("savefixture").executes(c -> {
                var request = new StackList(List.of(new ItemStack(Items.STONE)), "com.minecolonies.coremod.request.compostable", 16, 1, 128);
                ((SafeStockRequest) request).beautyFallback(64);
                try {
                    net.minecraft.nbt.NbtIo.writeCompressed(StackList.serialize(null, request), c.getSource().getServer()
                        .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("beauty-test-request.dat").toFile());
                } catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
                c.getSource().sendSuccess(() -> Component.literal("PASS fixture saved: override=128 fallback=64"), false);
                return 1;
            }))
            .then(Commands.literal("loadfixture").executes(c -> {
                try {
                    var tag = net.minecraft.nbt.NbtIo.readCompressed(c.getSource().getServer()
                        .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("beauty-test-request.dat").toFile());
                    var loaded = StackList.deserialize(null, tag);
                    check(tag.getInt("minecoloniesbeauty_override") == 128, "persisted override");
                    check(loaded.getLeftOver() == (ServerConfig.COMPOSTER_STOCK.get() ? 128 : 64), "persisted effective reserve");
                    c.getSource().sendSuccess(() -> Component.literal("PASS disk fixture effectiveReserve=" + loaded.getLeftOver()), false);
                    return 1;
                } catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
            }))
            .then(Commands.literal("status").executes(c -> {
                c.getSource().sendSuccess(() -> Component.literal("RUNTIME_FLAGS composter=" + ServerConfig.COMPOSTER_STOCK.get()
                    + " crusher=" + ServerConfig.CRUSHER_PROCESSING.get()), false);
                return 1;
            }))
            .then(Commands.literal("reserves").executes(c -> {
                boolean composter = ServerConfig.COMPOSTER_STOCK.get(), crusher = ServerConfig.CRUSHER_PROCESSING.get();
                try {
                    for (int override : new int[]{0, 4, 128}) {
                        var request = new StackList(List.of(new ItemStack(Items.STONE)), "com.minecolonies.coremod.request.compostable", 16, 1, override);
                        ((SafeStockRequest) request).beautyFallback(64);
                        for (boolean enabled : new boolean[]{true, false, true}) {
                            ServerConfig.COMPOSTER_STOCK.set(enabled);
                            for (boolean other : new boolean[]{true, false}) {
                                ServerConfig.CRUSHER_PROCESSING.set(other);
                                check(request.getLeftOver() == (enabled ? override : 64), "live reserve");
                                var tag = StackList.serialize(null, request);
                                check(tag.getInt("leftover") == 64, "native fallback on disk");
                                check(tag.getInt("minecoloniesbeauty_override") == override, "override on disk");
                                var loaded = StackList.deserialize(null, tag);
                                check(loaded.getLeftOver() == (enabled ? override : 64), "reloaded reserve");
                                var copy = (StackList) loaded.copyWithCount(7);
                                check(copy.getLeftOver() == (enabled ? override : 64), "child copy reserve");
                                check(((SafeStockRequest) copy).beautyFallback() == 64, "child fallback");
                            }
                        }
                    }
                    c.getSource().sendSuccess(() -> Component.literal("PASS transformed StackList: toggle, NBT reload, copy, zero override, independent flags"), false);
                    return 1;
                } finally {
                    ServerConfig.COMPOSTER_STOCK.set(composter);
                    ServerConfig.CRUSHER_PROCESSING.set(crusher);
                    ServerConfig.SPEC.save();
                }
            })));
    }
    private static void check(boolean condition, String label) {
        if (!condition) throw new IllegalStateException("FAIL " + label);
    }
}
