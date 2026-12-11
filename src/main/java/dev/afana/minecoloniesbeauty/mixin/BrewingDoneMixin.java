package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.core.client.gui.containers.WindowBrewingstandCrafting;
import dev.afana.minecoloniesbeauty.client.recipes.BrewingTeaching;
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.minecolonies.core.client.gui.containers.WindowBrewingstandCrafting$OnButtonPress", remap = false)
public abstract class BrewingDoneMixin {
    @Shadow @Final private WindowBrewingstandCrafting this$0;
    @Inject(method = {"onPress", "m_93750_"}, at = @At("HEAD"), cancellable = true)
    private void beauty$confirmChain(Button button, CallbackInfo callback) {
        if (BrewingTeaching.confirm(this$0)) callback.cancel();
    }
}
