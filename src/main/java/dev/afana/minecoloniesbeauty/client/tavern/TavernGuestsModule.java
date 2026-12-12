package dev.afana.minecoloniesbeauty.client.tavern;
import com.minecolonies.api.colony.buildings.modules.AbstractBuildingModuleView;
import com.ldtteam.blockui.views.BOWindow;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
public final class TavernGuestsModule extends AbstractBuildingModuleView {
    @Override public void deserialize(RegistryFriendlyByteBuf buf) { }
    @Override public BOWindow getWindow() { return new TavernGuestsWindow(buildingView); }
    @Override public Component getDesc() { return Component.literal("Guests"); }
    @Override public ResourceLocation getIconResourceLocation() { return ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/modules/entity.png"); }
}

