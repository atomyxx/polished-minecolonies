package dev.afana.minecoloniesbeauty.mixin;

import dev.afana.minecoloniesbeauty.herders.HerderGateAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FenceGateBlock.class, remap = false)
public abstract class HerderFenceCollisionMixin {
    @Inject(method = {"getCollisionShape", "m_5939_"}, at = @At("HEAD"), cancellable = true)
    private void beauty$allowAssignedHerder(BlockState state, BlockGetter level, BlockPos pos,
                                           CollisionContext context, CallbackInfoReturnable<VoxelShape> result) {
        if (context instanceof EntityCollisionContext entityContext
            && HerderGateAccess.mayPass(entityContext.getEntity(), pos)) {
            result.setReturnValue(Shapes.empty());
        }
    }
}
