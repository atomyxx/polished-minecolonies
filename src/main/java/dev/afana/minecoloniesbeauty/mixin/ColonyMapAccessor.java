package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.views.View;
import com.minecolonies.api.colony.ICitizenDataView;
import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.core.client.gui.map.WindowColonyMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Map;
@Mixin(value=WindowColonyMap.class,remap=false)
public interface ColonyMapAccessor {
    @Accessor("citizens") Map<ICitizenDataView,View> beauty$citizens();
    @Accessor("buildings") Map<IBuildingView,WindowColonyMap.MapDecoration> beauty$buildings();
}
