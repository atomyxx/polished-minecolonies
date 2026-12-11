package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.views.ScrollingList;
import com.minecolonies.core.client.gui.modules.building.RestaurantMenuModuleWindow;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.client.dining.DiningTooltipProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value = RestaurantMenuModuleWindow.class, remap = false)
public abstract class DiningTooltipMixin {
    @Inject(method = {"onOpened", "onUpdate"}, at = @At("TAIL"))
    private void beauty$dishRecipe(CallbackInfo ci) {
        if(!ClientConfig.DINING_MENU.get())return;
        var window=(RestaurantMenuModuleWindow)(Object)this;
        for(String id:new String[]{"resources","resourcesstock"}) {
            var list=window.findPaneOfTypeByID(id,ScrollingList.class);
            if(list==null)continue;
            var provider=((RecipeListProviderAccessor)list).beauty$provider();
            if(provider!=null && !(provider instanceof DiningTooltipProvider))list.setDataProvider(new DiningTooltipProvider(provider));
        }
    }
}
