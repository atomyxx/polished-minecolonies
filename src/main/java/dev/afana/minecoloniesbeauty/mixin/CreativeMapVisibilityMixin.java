package dev.afana.minecoloniesbeauty.mixin;

import dev.afana.minecoloniesbeauty.map.ColonyMapItems;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Rebuild both the tools tab and creative search after a server setting change.
@Mixin(value = CreativeModeTab.ItemDisplayParameters.class, remap = false)
public abstract class CreativeMapVisibilityMixin {
    @Inject(method = {"needsUpdate", "m_269247_"}, at = @At("HEAD"), cancellable = true)
    private void beauty$refreshMapListing(CallbackInfoReturnable<Boolean> result) {
        if (ColonyMapItems.creativeListingChanged()) result.setReturnValue(true);
    }
}
