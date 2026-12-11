package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.PaneBuilders;
import com.ldtteam.blockui.controls.Text;
import com.ldtteam.blockui.views.ScrollingList;
import com.minecolonies.core.client.gui.modules.building.GraveyardManagementWindow;
import com.minecolonies.core.colony.buildings.moduleviews.GraveyardManagementModuleView;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.death.DeathLocationText;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=GraveyardManagementWindow.class,remap=false)
public abstract class GraveyardLocationMixin {
    @Unique private GraveyardManagementModuleView beauty$module;
    @Inject(method="<init>",at=@At("TAIL"))
    private void beauty$remember(GraveyardManagementModuleView module,CallbackInfo ci){beauty$module=module;}
    @Inject(method="onOpened",at=@At("TAIL"))
    private void beauty$positions(CallbackInfo ci){
        if(!ClientConfig.DEATH_LOCATIONS.get())return;
        var window=(GraveyardManagementWindow)(Object)this;
        var list=window.findPaneOfTypeByID("graves",ScrollingList.class);
        var original=((RecipeListProviderAccessor)list).beauty$provider();
        list.setDataProvider(new ScrollingList.DataProvider(){
            public int getElementCount(){return original.getElementCount();}
            public void updateElement(int index,Pane row){
                original.updateElement(index,row);
                if(index>=beauty$module.getGraves().size())return;
                var pos=beauty$module.getGraves().get(index);
                int distance=(int)Math.sqrt(com.minecolonies.api.util.BlockPosUtil.getDistanceSquared(pos,beauty$module.getBuildingView().getPosition()));
                var line=DeathLocationText.grave(pos.getX(),pos.getY(),pos.getZ(),distance);
                var text=row.findPaneOfTypeByID("dist",Text.class);
                text.setPosition(4,12);text.setSize(row.getWidth()-8,10);
                text.setTextScale(Math.min(.85,(double)(row.getWidth()-8)/Math.max(1,Minecraft.getInstance().font.width(line))));
                text.setText(Component.literal(line));
                PaneBuilders.tooltipBuilder().hoverPane(text).append(Component.literal(line)).build();
            }
        });
    }
}
