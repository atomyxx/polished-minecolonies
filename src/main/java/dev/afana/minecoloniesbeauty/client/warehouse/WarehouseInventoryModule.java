package dev.afana.minecoloniesbeauty.client.warehouse;

import com.minecolonies.api.colony.buildings.modules.AbstractBuildingModuleView;
import com.ldtteam.blockui.views.BOWindow;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class WarehouseInventoryModule extends AbstractBuildingModuleView {
    @Override public void deserialize(RegistryFriendlyByteBuf buf) { }
    @Override public BOWindow getWindow() { return new WarehouseInventoryWindow(buildingView, true); }
    @Override public Component getDesc() { return Component.literal("Inventory"); }
    @Override public ResourceLocation getIconResourceLocation() { return ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/modules/inventory.png"); }
}
