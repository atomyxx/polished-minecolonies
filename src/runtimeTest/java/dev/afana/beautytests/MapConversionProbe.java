package dev.afana.beautytests;

import dev.afana.minecoloniesbeauty.map.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.*;
import net.minecraftforge.items.ItemStackHandler;

/** In-memory inventories only: no player or world storage is edited by this probe. */
final class MapConversionProbe {
    static int recipe(net.minecraft.commands.CommandSourceStack source) {
        var setting=dev.afana.minecoloniesbeauty.ServerConfig.COLONY_MAP_TELEPORT;
        boolean previous=setting.get();
        try {
            var recipe=(MapUpgradeRecipe)source.getServer().getRecipeManager()
                .byKey(new net.minecraft.resources.ResourceLocation("polishedminecolonies","colony_map_2")).orElseThrow();
            var menu=new net.minecraft.world.inventory.AbstractContainerMenu(null,0) {
                @Override public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player,int index){return ItemStack.EMPTY;}
                @Override public boolean stillValid(net.minecraft.world.entity.player.Player player){return true;}
            };
            var grid=new net.minecraft.world.inventory.TransientCraftingContainer(menu,3,3);
            for(int i=0;i<9;i++)grid.setItem(i,recipe.getIngredients().get(i).getItems()[0].copy());
            grid.getItem(4).getOrCreateTag().putInt("colony",417);
            var access=source.getLevel().registryAccess();
            setting.set(true);
            check(recipe.matches(grid,source.getLevel()),"enabled recipe matches");
            check(recipe.assemble(grid,access).getOrCreateTag().getInt("colony")==417,"crafting binding");
            setting.set(false);
            check(!recipe.matches(grid,source.getLevel()),"disabled recipe does not match");
            check(recipe.assemble(grid,access).isEmpty(),"disabled direct assembly has no output");
            setting.set(true);
            check(recipe.matches(grid,source.getLevel()) && recipe.assemble(grid,access).is(ColonyMapItems.MAP.get()),"re-enabled recipe works");
            for(int i=0;i<9;i++)check(grid.getItem(i).getCount()==1,"ingredients unchanged");
            source.sendSuccess(()->Component.literal("PASS map recipe: enabled, disabled, re-enabled, binding and unchanged ingredients"),false);
            return 1;
        } finally { setting.set(previous); }
    }
    static int run(net.minecraft.commands.CommandSourceStack source) {
        try {
            var map=new ItemStack(ColonyMapItems.MAP.get());
            map.getOrCreateTag().putInt("colony",417);
            map.getOrCreateTag().putString("beauty_dimension","minecraft:overworld");
            map.getOrCreateTag().putString("sentinel","retained");
            var nativeContainer=new SimpleContainer(3);
            nativeContainer.setItem(0,map.copy());nativeContainer.setItem(1,new ItemStack(Items.STONE,17));
            var convert=MapConversionEvents.class.getDeclaredMethod("convert",net.minecraft.world.Container.class);
            convert.setAccessible(true);
            check((Boolean)convert.invoke(null,nativeContainer),"native conversion");
            verify(nativeContainer.getItem(0));check(nativeContainer.getItem(1).getCount()==17,"other item count");
            check(!(Boolean)convert.invoke(null,nativeContainer),"no second conversion");
            var handler=new ItemStackHandler(3);handler.setStackInSlot(1,map.copy());handler.setStackInSlot(2,new ItemStack(Items.DIRT,23));
            var cap=MapConversionEvents.class.getDeclaredMethod("convert",net.minecraftforge.items.IItemHandlerModifiable.class);
            cap.setAccessible(true);check((Boolean)cap.invoke(null,handler),"capability conversion");
            var restored=new ItemStackHandler();restored.deserializeNBT(handler.serializeNBT());
            verify(restored.getStackInSlot(1));check(restored.getStackInSlot(2).getCount()==23,"capability save reload");
            check(map.is(ColonyMapItems.MAP.get()),"source remains upgraded");
            check(!(Boolean)cap.invoke(null,restored),"reload does not duplicate conversion");
            source.sendSuccess(()->Component.literal("PASS map conversion: native and capability inventories, colony/NBT/count preservation, idempotence and save/reload"),false);
            return 1;
        } catch(ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }
    private static void verify(ItemStack stack) {
        check(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()).toString().equals("minecolonies:colonymap"),"native map identity");
        check(stack.getCount()==1 && stack.getTag()!=null && stack.getTag().getInt("colony")==417,"count and binding");
        check(stack.getTag().getString("sentinel").equals("retained"),"custom data");
        var reloaded=ItemStack.of(stack.save(new CompoundTag()));check(ItemStack.matches(stack,reloaded),"item serialization");
    }
    private static void check(boolean value,String message) { if(!value)throw new IllegalStateException(message); }
}
