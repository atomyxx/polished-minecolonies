package dev.afana.minecoloniesbeauty.map;
import net.minecraft.core.registries.BuiltInRegistries;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.registries.*;
import net.neoforged.bus.api.IEventBus;
import java.util.function.Consumer;
public final class ColonyMapItems {
    public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(BuiltInRegistries.ITEM,BeautyAddon.MOD_ID);
    public static final java.util.function.Supplier<Item> MAP=ITEMS.register("colony_map_2",()->new TeleportMapItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredRegister<RecipeSerializer<?>> RECIPES=DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER,BeautyAddon.MOD_ID);
    public static final java.util.function.Supplier<RecipeSerializer<MapUpgradeRecipe>> UPGRADE=RECIPES.register("map_upgrade",MapUpgradeRecipe.Serializer::new);
    public static Consumer<ItemStack> openClient=stack->{};
    public static boolean enabled() {
        return dev.afana.minecoloniesbeauty.ServerConfig.SPEC.isLoaded()
            && dev.afana.minecoloniesbeauty.ServerConfig.COLONY_MAP_TELEPORT.get();
    }
    public static void register(IEventBus bus){ITEMS.register(bus);RECIPES.register(bus);bus.addListener(ColonyMapItems::creative);}
    private static boolean listed;
    public static boolean creativeListingChanged() { return listed != enabled(); }
    private static void creative(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.TOOLS_AND_UTILITIES) return;
        listed = enabled();
        if (listed) event.accept(MAP.get());
    }
    private ColonyMapItems(){}
}
