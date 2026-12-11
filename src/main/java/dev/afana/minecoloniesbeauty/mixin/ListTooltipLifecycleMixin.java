package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.BOGuiGraphics;
import com.ldtteam.blockui.controls.Tooltip;
import com.minecolonies.core.client.gui.WindowResourceList;
import com.minecolonies.core.client.gui.modules.building.RestaurantMenuModuleWindow;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=Pane.class,remap=false)
public abstract class ListTooltipLifecycleMixin {
    @Shadow protected Pane hoverSource;
    @Inject(method="drawLast",at=@At("HEAD"),cancellable=true)
    private void beauty$discardDetachedSource(BOGuiGraphics graphics,double x,double y,CallbackInfo ci) {
        var self=(Pane)(Object)this;
        if(!(self instanceof Tooltip) || hoverSource==null)return;
        var window=self.getWindow();
        if(!(window instanceof WindowResourceList) && !(window instanceof RestaurantMenuModuleWindow)
            && !(window instanceof dev.afana.minecoloniesbeauty.client.students.StudentsWindow)
            && !(window instanceof dev.afana.minecoloniesbeauty.client.stock.MinimumStockWindow))return;
        if (window instanceof WindowResourceList && !dev.afana.minecoloniesbeauty.ClientConfig.RESOURCE_SCROLL.get()
            || window instanceof RestaurantMenuModuleWindow && !dev.afana.minecoloniesbeauty.ClientConfig.DINING_MENU.get()
            || window instanceof dev.afana.minecoloniesbeauty.client.students.StudentsWindow && !dev.afana.minecoloniesbeauty.ClientConfig.STUDENTS.get()
            || window instanceof dev.afana.minecoloniesbeauty.client.stock.MinimumStockWindow && !dev.afana.minecoloniesbeauty.ClientConfig.MINIMUM_STOCK.get()) return;
        boolean attached=hoverSource.getHoverPane()==self && dev.afana.minecoloniesbeauty.ui.AttachedPath.visible(
            hoverSource,(Pane)window,Pane::getParent,Pane::isVisible,
            (parent,child)->parent instanceof com.ldtteam.blockui.views.View view && view.getChildren().contains(child));
        if(!attached){hoverSource=null;self.hide();ci.cancel();}
    }
}
