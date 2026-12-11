package dev.afana.minecoloniesbeauty.client.research;

import com.ldtteam.blockui.BOScreen;
import com.minecolonies.core.client.gui.WindowResearchTree;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import dev.afana.minecoloniesbeauty.ClientConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BeautyAddon.MOD_ID, value = Dist.CLIENT)
public final class ResearchScreenEvents {
    @SubscribeEvent
    public static void opening(ScreenEvent.Opening event) {
        if (!ClientConfig.RESEARCH_MENU.get() || !(event.getNewScreen() instanceof BOScreen screen)
            || !(screen.getWindow() instanceof WindowResearchTree original) || original instanceof ResearchWorkspace) return;
        var data = (ResearchTreeAccess) original;
        event.setNewScreen(new ResearchWorkspace(data.beautyBranch(), data.beautyBuilding(), data.beautyPrevious()).getScreen());
    }
    private ResearchScreenEvents() { }
}
