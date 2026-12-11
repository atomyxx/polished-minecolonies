package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.views.BOWindow;
import com.minecolonies.core.colony.buildings.moduleviews.MinimumStockModuleView;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.client.stock.MinimumStockWindow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MinimumStockModuleView.class, remap = false)
public abstract class MinimumStockWindowMixin {
    @Inject(method = "getWindow", at = @At("HEAD"), cancellable = true)
    private void beauty$stock(CallbackInfoReturnable<BOWindow> callback) {
        if (ClientConfig.MINIMUM_STOCK.get()) callback.setReturnValue(new MinimumStockWindow((MinimumStockModuleView)(Object)this));
    }
}
