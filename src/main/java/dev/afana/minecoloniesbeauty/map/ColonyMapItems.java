package dev.afana.minecoloniesbeauty.map;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.registries.*;
import net.minecraftforge.eventbus.api.IEventBus;
import java.util.function.Consumer;
public final class ColonyMapItems {
    public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,BeautyAddon.MOD_ID);
    public static final RegistryObject<Item> MAP=ITEMS.register("colony_map_2",()->new TeleportMapItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredRegister<RecipeSerializer<?>> RECIPES=DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS,BeautyAddon.MOD_ID);
    public static final RegistryObject<RecipeSerializer<MapUpgradeRecipe>> UPGRADE=RECIPES.register("map_upgrade",MapUpgradeRecipe.Serializer::new);
    public static Consumer<ItemStack> openClient=stack->{};
    public static boolean enabled() {
        return dev.afana.minecoloniesbeauty.ServerConfig.SPEC.isLoaded()
            && dev.afana.minecoloniesbeauty.ServerConfig.COLONY_MAP_TELEPORT.get();
    }
    public static void register(IEventBus bus){ITEMS.register(bus);RECIPES.register(bus);bus.addListener(ColonyMapItems::creative);}
    private static boolean listed;
    public static boolean creativeListingChanged() { return listed != enabled(); }
    private static void creative(net.minecraftforge.event.BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.TOOLS_AND_UTILITIES) return;
        listed = enabled();
        if (listed) event.accept(MAP.get());
    }
    private ColonyMapItems(){}
}
