package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.views.BOWindow;
import com.minecolonies.core.client.gui.AbstractWindowSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(value = AbstractWindowSkeleton.class, remap = false)
public interface GuestWindowParentAccessor {
    @Accessor("parent") BOWindow beauty$parent();
    @Mutable @Accessor("parent") void beauty$parent(BOWindow parent);
}
