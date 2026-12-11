package dev.afana.minecoloniesbeauty.mixin;
import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.core.client.gui.AbstractWindowWorkerModuleBuilding;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.students.StudentsNetwork;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value = AbstractWindowWorkerModuleBuilding.class, remap = false)
public abstract class StudentsWorkerWindowMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void beauty$studentsTab(IBuildingView building, ResourceLocation resource, CallbackInfo ci) {
        if (dev.afana.minecoloniesbeauty.client.ClientServices.students() && StudentsNetwork.supports(building.getBuildingType())) {
            var button = ((AbstractWindowWorkerModuleBuilding<?>)(Object)this).findPaneByID("hire");
            if (button != null) button.hide();
            var workers = ((AbstractWindowWorkerModuleBuilding<?>)(Object)this)
                .findPaneOfTypeByID("workers", com.ldtteam.blockui.views.ScrollingList.class);
            var recall = ((AbstractWindowWorkerModuleBuilding<?>)(Object)this).findPaneByID("recall");
            if (workers != null && recall != null) {
                int height = recall.getY() - workers.getY() - 1;
                workers.setSize(workers.getWidth(), height);
                workers.setMaxHeight(height);
            }
        }
    }
}
