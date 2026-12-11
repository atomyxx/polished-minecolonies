package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.core.client.gui.containers.WindowBrewingstandCrafting;
import dev.afana.minecoloniesbeauty.client.jei.BrewingOutputGhostHandler;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;

@Pseudo
@Mixin(targets = "com.minecolonies.core.compatibility.jei.transfer.AbstractTeachingGuiHandler", remap = false)
public abstract class BrewingGhostMixin {
    @Inject(method = "getTargetsTyped", at = @At("HEAD"), cancellable = true)
    private <I> void beauty$brewingTargets(AbstractContainerScreen<?> screen, ITypedIngredient<I> ingredient, boolean start,
            CallbackInfoReturnable<List<IGhostIngredientHandler.Target<I>>> callback) {
        if (screen instanceof WindowBrewingstandCrafting brewing && ingredient.getIngredient() instanceof ItemStack stack
            && BrewingOutputGhostHandler.handles(stack))
            callback.setReturnValue(BrewingOutputGhostHandler.targets(brewing, ingredient));
    }
}
