package dev.afana.minecoloniesbeauty.client.research;

import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.api.research.IGlobalResearch;
import com.minecolonies.core.client.gui.modules.building.UniversityModuleWindow;
import net.minecraft.resources.ResourceLocation;
import java.util.List;

public interface ResearchTreeAccess {
    record Node(IGlobalResearch research, int x, int y) { }
    IBuildingView beautyBuilding();
    ResourceLocation beautyBranch();
    UniversityModuleWindow beautyPrevious();
    List<Node> beautyNodes();
}
