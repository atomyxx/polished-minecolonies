package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.views.BOWindow;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingWareHouse;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.client.warehouse.WarehouseInventoryWindow;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value = BuildingWareHouse.View.class, remap = false)
public abstract class WarehouseDefaultTabMixin {
    @Inject(method = "getWindow", at = @At("HEAD"), cancellable = true)
    private void beauty$defaultInventory(CallbackInfoReturnable<BOWindow> ci) {
        // Only a fresh world interaction; the Main sidebar tab must remain reachable.
        if (Minecraft.getInstance().screen == null && ClientConfig.WAREHOUSE_INVENTORY.get()
            && net.minecraftforge.fml.ModList.get().isLoaded("storagenetwork"))
            ci.setReturnValue(new WarehouseInventoryWindow((BuildingWareHouse.View)(Object)this, true, true));
    }
}
