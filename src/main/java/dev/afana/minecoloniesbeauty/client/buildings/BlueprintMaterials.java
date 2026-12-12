package dev.afana.minecoloniesbeauty.client.buildings;

import com.ldtteam.structurize.blueprints.v1.Blueprint;
import com.ldtteam.structurize.storage.StructurePackMeta;
import com.ldtteam.structurize.storage.StructurePacks;
import com.ldtteam.structurize.placement.handlers.placement.PlacementHandlers;
import com.ldtteam.structurize.placement.structure.CreativeStructureHandler;
import com.ldtteam.structurize.api.RotationMirror;
import com.ldtteam.structurize.util.BlockInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/** Read-only blueprint estimate. Never places blocks or sends a build request. */
public final class BlueprintMaterials {
    public record Variant(String label, Path path) {}
    public static CompletableFuture<List<Variant>> variants(StructurePackMeta pack, com.minecolonies.api.colony.buildings.registry.BuildingEntry building, int level) {
        return CompletableFuture.supplyAsync(() -> {
            try (var paths = Files.walk(pack.getPath())) {
                return paths.filter(Files::isRegularFile).filter(p -> {
                    String file=p.getFileName().toString();
                    if(!file.matches(".*(?<![0-9])"+level+"\\.blueprint"))return false;
                    var blueprint=StructurePacks.getBlueprint(pack.getName(),p,net.minecraft.client.Minecraft.getInstance().level.registryAccess());
                    return blueprint!=null&&blueprint.getBlockState(blueprint.getPrimaryBlockOffset()).getBlock()==building.getBuildingBlock();
                }).sorted().map(p -> new Variant(pack.getPath().relativize(p).toString().replace('\\','/'), p)).toList();
            } catch (java.io.IOException e) { throw new java.util.concurrent.CompletionException(e); }
        });
    }
    private final Blueprint blueprint;
    private final List<BlockInfo> blocks;
    private final CreativeStructureHandler context;
    private final List<ItemStack> totals = new ArrayList<>();
    private int cursor, skipped;
    public BlueprintMaterials(Blueprint blueprint) {
        this.blueprint = blueprint;
        blocks = blueprint.getBlockInfoAsList();
        context = new CreativeStructureHandler(Minecraft.getInstance().level, BlockPos.ZERO, blueprint, RotationMirror.NONE, true);
    }
    public boolean tick() {
        int end = Math.min(cursor + 256, blocks.size());
        for (; cursor < end; cursor++) {
            var block = blocks.get(cursor);
            if (block.getState().isAir()) continue;
            try {
                for (var stack : PlacementHandlers.getRequiredItemsForState(Minecraft.getInstance().level,
                    block.getPos(), block.getState(), block.getTileEntityData(), context)) {
                    if (stack.isEmpty()) continue;
                    var existing = totals.stream().filter(s -> ItemStack.isSameItemSameComponents(s, stack)).findFirst();
                    if (existing.isPresent()) existing.get().grow(stack.getCount()); else totals.add(stack.copy());
                }
            } catch (RuntimeException ex) { skipped++; }
        }
        return cursor == blocks.size();
    }
    public List<ItemStack> items() { return totals.stream().sorted(Comparator.comparing(s -> s.getHoverName().getString())).toList(); }
    public int skipped() { return skipped; }
}
