package dev.afana.minecoloniesbeauty.mixin;
import com.minecolonies.core.colony.managers.EventDescriptionManager;
import com.minecolonies.api.colony.colonyEvents.descriptions.IColonyEventDescription;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.ArrayDeque;
@Mixin(value=EventDescriptionManager.class,remap=false)
public interface HistoryEventsAccessor {
    @Accessor("eventDescs") ArrayDeque<IColonyEventDescription> beauty$events();
}
