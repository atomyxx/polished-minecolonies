package dev.afana.minecoloniesbeauty.mixin;

import com.ldtteam.blockui.views.BOWindow;
import com.minecolonies.core.colony.buildings.moduleviews.UniversityResearchModuleView;
import com.minecolonies.core.client.gui.modules.building.UniversityModuleWindow;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.client.research.ResearchWorkspace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = UniversityResearchModuleView.class, remap = false)
public abstract class ResearchWindowMixin {
    @Inject(method = "getWindow", at = @At("HEAD"), cancellable = true)
    private void beauty$research(CallbackInfoReturnable<BOWindow> callback) {
        if (!ClientConfig.RESEARCH_MENU.get()) return;
        var module = (UniversityResearchModuleView) (Object) this;
        var previous = new UniversityModuleWindow(module);
        var branches = ResearchWorkspace.branches(previous);
        var first = branches.stream().filter(branch -> previous.getHidingRequirementDesc(branch).isEmpty()).findFirst();
        if (first.isPresent()) callback.setReturnValue(new ResearchWorkspace(first.get(), module.getBuildingView(), previous));
    }
}
