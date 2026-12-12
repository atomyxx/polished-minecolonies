package dev.afana.minecoloniesbeauty.map;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public final class MapDowngrade {
    public static CompoundTag convertData(CompoundTag source) {
        var result=source.copy();
        if(result.getString("id").equals("polishedminecolonies:colony_map_2"))result.putString("id","minecolonies:colonymap");
        return result;
    }
    public static ItemStack convert(ItemStack stack) {
        if(!stack.is(ColonyMapItems.MAP.get()))return stack;
        var result=stack.transmuteCopy(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("minecolonies:colonymap")),stack.getCount());
        return result.isEmpty()?stack:result;
    }
    private MapDowngrade() { }
}
