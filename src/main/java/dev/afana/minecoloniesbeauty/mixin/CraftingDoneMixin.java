package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.core.client.gui.containers.WindowCrafting;
import dev.afana.minecoloniesbeauty.client.recipes.CraftingTeaching;
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WindowCrafting.class, remap = false)
public abstract class CraftingDoneMixin {
    @Inject(method = "onDoneClicked", at = @At("HEAD"), cancellable = true)
    private void beauty$review(Button button, CallbackInfo callback) {
        if (CraftingTeaching.review((WindowCrafting)(Object)this, button)) callback.cancel();
    }
}
