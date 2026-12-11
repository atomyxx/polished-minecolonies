package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.core.colony.buildings.views.AbstractBuildingView;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingWareHouse;
import com.minecolonies.api.colony.buildings.modules.IBuildingModuleView;
import dev.afana.minecoloniesbeauty.client.warehouse.WarehouseInventoryModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.*;

@Mixin(value = AbstractBuildingView.class, remap = false)
public abstract class WarehouseTabsMixin {
    @Inject(method = "getAllModuleViews", at = @At("RETURN"), cancellable = true)
    private void beauty$inventoryTab(CallbackInfoReturnable<List<IBuildingModuleView>> callback) {
        var building = (AbstractBuildingView)(Object)this;
        if (dev.afana.minecoloniesbeauty.client.ClientServices.students()
            && dev.afana.minecoloniesbeauty.students.StudentsNetwork.supports(building.getBuildingType())) {
            var views = new ArrayList<>(callback.getReturnValue());
            var module = new dev.afana.minecoloniesbeauty.client.students.StudentsModule();
            module.setBuildingView(building); module.setColonyView(building.getColony());
            views.add(0,module); callback.setReturnValue(List.copyOf(views));
        }
        if ((Object)this instanceof com.minecolonies.core.colony.buildings.modules.TavernBuildingModule.View tavern
            && dev.afana.minecoloniesbeauty.ClientConfig.TAVERN_GUESTS.get()) {
            var views = new ArrayList<>(callback.getReturnValue());
            var module = new dev.afana.minecoloniesbeauty.client.tavern.TavernGuestsModule();
            module.setBuildingView(tavern); module.setColonyView(tavern.getColony());
            views.add(0,module); callback.setReturnValue(List.copyOf(views));
        }
        if ((Object) this instanceof BuildingWareHouse.View warehouse
            && dev.afana.minecoloniesbeauty.ClientConfig.WAREHOUSE_INVENTORY.get()
            && net.minecraftforge.fml.ModList.get().isLoaded("storagenetwork")) {
            List<IBuildingModuleView> views = new ArrayList<>(callback.getReturnValue());
            var module = new WarehouseInventoryModule();
            module.setBuildingView(warehouse); module.setColonyView(warehouse.getColony());
            views.add(0, module); callback.setReturnValue(List.copyOf(views));
        }
    }
}
