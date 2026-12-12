package dev.afana.minecoloniesbeauty.client.students;
import com.minecolonies.api.colony.buildings.modules.AbstractBuildingModuleView;
import com.ldtteam.blockui.views.BOWindow;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
public final class StudentsModule extends AbstractBuildingModuleView {
    @Override public void deserialize(RegistryFriendlyByteBuf buf) { }
    @Override public BOWindow getWindow() { return new StudentsWindow(buildingView); }
    @Override public Component getDesc() { return Component.literal("Students"); }
    @Override public ResourceLocation getIconResourceLocation() { return ResourceLocation.fromNamespaceAndPath("minecolonies","textures/gui/modules/entity.png"); }
}
