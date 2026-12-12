package dev.afana.minecoloniesbeauty.client.research;

import com.ldtteam.blockui.BOScreen;
import com.minecolonies.core.client.gui.WindowResearchTree;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import dev.afana.minecoloniesbeauty.ClientConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@net.neoforged.fml.common.EventBusSubscriber(modid = BeautyAddon.MOD_ID, value = Dist.CLIENT)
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
