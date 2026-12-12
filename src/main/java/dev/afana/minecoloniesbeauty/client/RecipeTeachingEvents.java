package dev.afana.minecoloniesbeauty.client;


import com.minecolonies.core.client.gui.containers.WindowCrafting;
import com.minecolonies.core.client.gui.containers.WindowFurnaceCrafting;
import com.minecolonies.core.network.messages.server.TransferRecipeCraftingTeachingMessage;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import dev.afana.minecoloniesbeauty.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import java.util.Map;

@net.neoforged.fml.common.EventBusSubscriber(modid = BeautyAddon.MOD_ID, value = Dist.CLIENT)
public final class RecipeTeachingEvents {
    @SubscribeEvent
    public static void clearRecipe(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!ClientConfig.RECIPE_TEACHING.get() || event.getButton() != 1
            || !(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
        boolean crafting = screen instanceof WindowCrafting;
        if (!crafting && !(screen instanceof WindowFurnaceCrafting)) return;
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.containerMenu != screen.getMenu()) return;
        var result = screen.getMenu().getSlot(crafting ? 0 : 1);
        double x = event.getMouseX() - screen.getGuiLeft(), y = event.getMouseY() - screen.getGuiTop();
        if (!result.isActive() || !result.hasItem() || x < result.x || x >= result.x + 16
            || y < result.y || y >= result.y + 16) return;
        boolean complete = crafting && ((WindowCrafting) screen).isCompleteCrafting();
        // Original MineColonies transfer protocol replaces all ghost inputs; no teaching message is sent.
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new TransferRecipeCraftingTeachingMessage(Map.of(), complete));
        if (crafting) {
            var menu = ((WindowCrafting) screen).getMenu();
            for (int i = 0; i < menu.craftMatrix.getContainerSize(); i++) menu.craftMatrix.setItem(i, ItemStack.EMPTY);
        } else screen.getMenu().getSlot(0).set(ItemStack.EMPTY);
        result.set(ItemStack.EMPTY);
        event.setCanceled(true);
    }
    private RecipeTeachingEvents() { }
}
