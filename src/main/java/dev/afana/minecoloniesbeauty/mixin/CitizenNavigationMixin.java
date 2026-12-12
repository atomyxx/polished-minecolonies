package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.PaneBuilders;
import com.ldtteam.blockui.controls.ButtonImage;
import com.ldtteam.blockui.views.BOWindow;
import com.minecolonies.api.colony.ICitizenDataView;
import com.minecolonies.api.colony.IVisitorViewData;
import com.minecolonies.core.client.gui.citizen.AbstractWindowCitizen;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.client.citizen.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=AbstractWindowCitizen.class,remap=false)
public abstract class CitizenNavigationMixin {
    @Inject(method="<init>",at=@At("TAIL"))
    private void beauty$tabs(ICitizenDataView citizen,ResourceLocation ui,CallbackInfo ci){
        boolean history = ClientConfig.CITIZEN_HISTORY.get() && !(citizen instanceof IVisitorViewData);
        if (!ClientConfig.CITIZEN_MENU.get() && !history) return;
        var window=(AbstractWindowCitizen)(Object)this;
        String[] tabs={"main","request","inventory","happiness","family","job"};
        for(int i=0;i<tabs.length;i++){window.findPaneByID(tabs[i]+"Tab").setPosition(0,28+i*28);window.findPaneByID(tabs[i]+"Icon").setPosition(5,31+i*28);}
        if(!history)return;
        // Reserve the existing bottom navigation slot; developer tools move to the unused top slot.
        window.findPaneByID("debugTab").setPosition(0,8);window.findPaneByID("debugIcon").setPosition(5,11);
        var tab=new ButtonImage();tab.setPosition(0,196);tab.setSize(32,26);
        tab.setImage(ResourceLocation.fromNamespaceAndPath("minecolonies","textures/gui/modules/tab_left_side2.png"));
        tab.setHandler(b->beauty$open(window,new CitizenHistoryWindow(citizen)));window.addChild(tab);
        var icon=new ButtonImage();icon.setPosition(5,199);icon.setSize(20,20);
        icon.setImage(ResourceLocation.fromNamespaceAndPath("minecolonies","textures/gui/modules/stats.png"));
        icon.setHandler(b->beauty$open(window,new CitizenHistoryWindow(citizen)));window.addChild(icon);
        PaneBuilders.tooltipBuilder().hoverPane(icon).append(Component.literal("History")).build();
    }
    private static void beauty$open(BOWindow current,BOWindow next){
        ((GuestWindowParentAccessor)next).beauty$parent(((GuestWindowParentAccessor)current).beauty$parent());next.open();
    }
}
