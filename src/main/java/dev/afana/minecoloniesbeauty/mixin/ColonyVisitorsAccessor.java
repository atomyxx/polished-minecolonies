package dev.afana.minecoloniesbeauty.mixin;
import com.minecolonies.core.colony.ColonyView;
import com.minecolonies.api.colony.IVisitorViewData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Map;
@Mixin(value = ColonyView.class, remap = false)
public interface ColonyVisitorsAccessor {
    @Accessor("visitors") Map<Integer, IVisitorViewData> beauty$visitors();
}
