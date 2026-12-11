package dev.afana.minecoloniesbeauty.map;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
public final class MapUpgradeRecipe extends ShapedRecipe {
    private MapUpgradeRecipe(ShapedRecipe base){super(base.getId(),base.getGroup(),base.category(),base.getWidth(),base.getHeight(),base.getIngredients(),base.getResultItem(RegistryAccess.EMPTY),base.showNotification());}
    @Override public boolean matches(CraftingContainer grid,net.minecraft.world.level.Level level) {
        return ColonyMapItems.enabled() && super.matches(grid,level);
    }
    @Override public ItemStack assemble(CraftingContainer grid,RegistryAccess access){
        if(!ColonyMapItems.enabled())return ItemStack.EMPTY;
        var output=super.assemble(grid,access);
        for(int i=0;i<grid.getContainerSize();i++){
            var input=grid.getItem(i);
            if(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(input.getItem()).equals(new ResourceLocation("minecolonies","colonymap"))&&input.hasTag()){
                MapBinding.copy(input.getTag(),output.getOrCreateTag());
            }
        }
        return output;
    }
    @Override public RecipeSerializer<?> getSerializer(){return ColonyMapItems.UPGRADE.get();}
    public static final class Serializer implements RecipeSerializer<MapUpgradeRecipe>{
        private final ShapedRecipe.Serializer delegate=new ShapedRecipe.Serializer();
        public MapUpgradeRecipe fromJson(ResourceLocation id,JsonObject json){return new MapUpgradeRecipe(delegate.fromJson(id,json));}
        public MapUpgradeRecipe fromNetwork(ResourceLocation id,FriendlyByteBuf buf){return new MapUpgradeRecipe(delegate.fromNetwork(id,buf));}
        public void toNetwork(FriendlyByteBuf buf,MapUpgradeRecipe recipe){delegate.toNetwork(buf,recipe);}
    }
}
