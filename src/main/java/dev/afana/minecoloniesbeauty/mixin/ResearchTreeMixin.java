package dev.afana.minecoloniesbeauty.mixin;

import com.ldtteam.blockui.views.ZoomDragView;
import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.api.research.IGlobalResearch;
import com.minecolonies.core.client.gui.WindowResearchTree;
import com.minecolonies.core.client.gui.modules.building.UniversityModuleWindow;
import dev.afana.minecoloniesbeauty.client.research.ResearchTreeAccess;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.ArrayList;
import java.util.List;

@Mixin(value = WindowResearchTree.class, remap = false)
public abstract class ResearchTreeMixin implements ResearchTreeAccess {
    @Shadow @Final private IBuildingView building;
    @Shadow @Final private ResourceLocation branch;
    @Shadow @Final private UniversityModuleWindow last;
    @Unique private List<Node> beauty$nodes;
    @Override public IBuildingView beautyBuilding() { return building; }
    @Override public ResourceLocation beautyBranch() { return branch; }
    @Override public UniversityModuleWindow beautyPrevious() { return last; }
    @Override public List<Node> beautyNodes() { return beauty$nodes == null ? List.of() : List.copyOf(beauty$nodes); }
    @Redirect(method="generateResearchTooltips",at=@At(value="INVOKE",target="Lcom/minecolonies/api/research/IResearchEffect;getName()Lnet/minecraft/network/chat/contents/TranslatableContents;"))
    private net.minecraft.network.chat.contents.TranslatableContents beauty$minePatrolText(com.minecolonies.api.research.IResearchEffect effect){
        if(effect.getId().equals(com.minecolonies.api.research.util.ResearchConstants.FIRE_RES)
            && dev.afana.minecoloniesbeauty.ServerConfig.SPEC.isLoaded() && dev.afana.minecoloniesbeauty.ServerConfig.MINE_GUARD_FIRE_RESISTANCE.get())
            return new net.minecraft.network.chat.contents.TranslatableContents("polishedminecolonies.research.minefire",null,new Object[0]);
        return effect.getName();
    }
    @Inject(method = "drawResearchItem", at = @At("RETURN"))
    private void beauty$capture(ZoomDragView view, int x, int y, IGlobalResearch research, boolean abandoned,
                                CallbackInfoReturnable<Boolean> callback) {
        if (beauty$nodes == null) beauty$nodes = new ArrayList<>();
        beauty$nodes.add(new Node(research, x, y));
    }
}
