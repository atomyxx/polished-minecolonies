package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.api.colony.buildings.ModBuildings;
import com.minecolonies.api.colony.buildings.modules.settings.*;
import com.minecolonies.core.colony.buildings.moduleviews.SettingsModuleView;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingComposter;
import dev.afana.minecoloniesbeauty.ClientConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;

@Mixin(value=SettingsModuleView.class,remap=false)
public abstract class ComposterSettingsMixin {
    @Inject(method="getSettingsToShow",at=@At("RETURN"),cancellable=true)
    private void beauty$relocatedReserve(CallbackInfoReturnable<List<ISettingKey<? extends ISetting<?>>>> ci) {
        var module=(SettingsModuleView)(Object)this;
        if(ClientConfig.COMPOSTER_MENU.get() && module.getBuildingView()!=null
            && module.getBuildingView().getBuildingType()==ModBuildings.composter.get())
            ci.setReturnValue(ci.getReturnValue().stream().filter(key->!key.equals(BuildingComposter.MIN)).toList());
    }
}
