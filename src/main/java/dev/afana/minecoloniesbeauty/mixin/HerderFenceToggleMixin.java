package dev.afana.minecoloniesbeauty.mixin;

import dev.afana.minecoloniesbeauty.herders.HerderGateAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.minecolonies.core.entity.ai.minimal.EntityAIInteractToggleAble$FenceToggle", remap = false)
public abstract class HerderFenceToggleMixin {
    @Inject(method = {"toggleBlock", "toggleBlockClosed"}, at = @At("HEAD"), cancellable = true, require = 2)
    private void beauty$leaveGateUntouched(Entity entity, BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
        if (HerderGateAccess.mayPass(entity, pos)) ci.cancel();
    }
}
